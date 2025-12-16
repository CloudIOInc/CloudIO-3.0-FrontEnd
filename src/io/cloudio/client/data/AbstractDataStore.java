/*
 * Copyright (c) 2014 - present CloudIO Inc.
 * 440 N. Wolfe Rd., Sunnyvale, CA 94085
 * All rights reserved.
 *
 * This software is the confidential and proprietary information of
 * CloudIO Inc. ("Confidential Information").  You shall not disclose
 * such Confidential Information and shall use it only in accordance
 * with the terms of the license agreement you entered into with CloudIO.
 */

package io.cloudio.client.data;

import static io.cloudio.client.metadata.records.MetaProps.autoQuery;
import static io.cloudio.client.metadata.records.MetaProps.comboDataSource;
import static io.cloudio.client.metadata.records.MetaProps.dataSourceAlias;
import static io.cloudio.client.metadata.records.MetaProps.defaultRowCount;
import static io.cloudio.client.metadata.records.MetaProps.defaultWhereClause;
import static io.cloudio.client.metadata.records.MetaProps.deleteAllowed;
import static io.cloudio.client.metadata.records.MetaProps.displayAttribute;
import static io.cloudio.client.metadata.records.MetaProps.executeCountSql;
import static io.cloudio.client.metadata.records.MetaProps.executeDistinctSql;
import static io.cloudio.client.metadata.records.MetaProps.insertAllowed;
import static io.cloudio.client.metadata.records.MetaProps.itemId;
import static io.cloudio.client.metadata.records.MetaProps.itemType;
import static io.cloudio.client.metadata.records.MetaProps.lovDataSource;
import static io.cloudio.client.metadata.records.MetaProps.makeNewRecordsDirty;
import static io.cloudio.client.metadata.records.MetaProps.maxRows;
import static io.cloudio.client.metadata.records.MetaProps.orderByClause;
import static io.cloudio.client.metadata.records.MetaProps.parentDataSource;
import static io.cloudio.client.metadata.records.MetaProps.remoteFilter;
import static io.cloudio.client.metadata.records.MetaProps.selectMapping;
import static io.cloudio.client.metadata.records.MetaProps.updateAllowed;
import static io.cloudio.client.metadata.records.MetaProps.useExistingDataSource;
import static io.cloudio.client.metadata.records.MetaProps.valueAttribute;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import com.google.gwt.core.client.Scheduler;
import com.google.gwt.core.client.Scheduler.ScheduledCommand;
import com.google.gwt.user.client.Window;

import elemental2.dom.DomGlobal;
import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import elemental2.promise.Promise.PromiseExecutorCallbackFn.ResolveCallbackFn;
import gwt.interop.utils.client.JSON;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.Console;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.StoreQueryCountMonitor.Job;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.OrderedMap;
import io.cloudio.client.metadata.DataEventBus;
import io.cloudio.client.metadata.EventHandler;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.AbortError;
import io.cloudio.client.utils.HandlePromiseRejection;
import io.cloudio.client.utils.IOCommonUtils;
import io.cloudio.client.utils.StringUtil;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public abstract class AbstractDataStore extends BaseDataStore implements AbstractStoreIface {

  private static final String TILDE_DELIMITER = "~";
  private static final String PERCENT_DELIMITER = "%";
  private static final String COMMA_DELIMITER = ",";
  private static final String TIME_SELECT = "timeSelect";
  private static Map<Object> dataStoreCache = Immutable.Map();
  @JsIgnore
  public static final String STORE_KEY = "$iostore$";
  @JsIgnore
  public static final Record DEV_RECORD = new Record("DEV_RECORD");

  static final Map<Double> EMPTY_RECORD_INDEX = Immutable.Map();
  static final OrderedMap<Record> EMPTY_SELECTION = Immutable.OrderedMap();
  private List<Object> attributeColumns = Immutable.List();

  @JsIgnore
  private boolean isUsedInTransaction = false;

  @JsIgnore
  private boolean isUsingPagination = false;

  public boolean isUsingPagination() {
    return isUsingPagination;
  }

  public void setIsUsingPagination(boolean isUsingPagination) {
    this.isUsingPagination = isUsingPagination;
  }

  public boolean getIsUsedInTransaction() {
    return isUsedInTransaction;
  }

  public void setIsUsedInTransaction(boolean isUsedInTransaction) {
    this.isUsedInTransaction = isUsedInTransaction;
  }

  @JsIgnore
  private static void checkAndDoAutoQuery(final AbstractDataStore store) {
    if (store != null && store.doAutoQuery) {
      store.doAutoQuery = false;
      // defer to avoid Cannot update during an existing state transition
      // (such as within `render`)
      Scheduler.get().scheduleDeferred(new ScheduledCommand() {
        @Override
        public void execute() {
          store.query().catch_(IOReactAPI.getIO()::handleCatchError);
        }
      });
    }
  }

  public static Array<String> getPageDataSourceAliasList(String pageState) {
    Array<String> list = JsArray.create();
    List<Object> path = StoreUtils.getPath(pageState);
    while (path.size > 1) {
      Map<Map<AbstractDataStore>> map = dataStoreCache.getIn(path);
      if (map != null) {
        String aliasName = path.get(path.size - 1).toString();
        map.forEach((value, key) -> {
          boolean isExists = isStoreKey(aliasName, key);
          if (isExists) return false;
          if (value.has(STORE_KEY) && !value.get(STORE_KEY).comboStore && !value.get(STORE_KEY).lovStore)
            list.push(key);
          return true;
        });
      }
      path = path.pop();
    }
    return list;
  }

  private static boolean isStoreKey(String aliasName, String key) {
    if (STORE_KEY.equals(key)) {
      // Key will be STORE_KEY only in case of comboStore or lovStore.
      Platform.get().showError("Developer Error",
              "Please change the page state. Its matching with one of the datastore alias [<b>" + aliasName
                      + "</b>] in the parent page.",
              true);
      return true;
    }
    return false;
  }

  public static Array<String> getPageAllDataSourceAliasList(String pageState) {
    Array<String> list = JsArray.create();
    List<Object> path = StoreUtils.getPath(pageState);
    while (path.size > 1) {
      Map<Map<AbstractDataStore>> map = dataStoreCache.getIn(path);
      if (map != null) {
        String aliasName = path.get(path.size - 1).toString();
        map.forEach((value, key) -> {
          boolean isExists = isStoreKey(aliasName, key);
          if (isExists) return false;
          if (value.has(STORE_KEY)) list.push(key);
          return true;
        });
      }
      path = path.pop();
    }
    return list;
  }

  public static Array<String> getPageLOVDataSourceAliasList(String pageState) {
    Array<String> list = JsArray.create();
    List<Object> path = StoreUtils.getPath(pageState);
    while (path.size > 1) {
      Map<Map<AbstractDataStore>> map = dataStoreCache.getIn(path);
      if (map != null) {
        String aliasName = path.get(path.size - 1).toString();
        map.forEach((value, key) -> {
          boolean isExists = isStoreKey(aliasName, key);
          if (isExists) return false;
          if (value.has(STORE_KEY) && value.get(STORE_KEY).lovStore) list.push(key);
          return true;
        });
      }
      path = path.pop();
    }
    return list;
  }

  public static Array<String> getPageComboDataSourceAliasList(String pageState) {
    Array<String> list = JsArray.create();
    List<Object> path = StoreUtils.getPath(pageState);
    while (path.size > 1) {
      Map<Map<AbstractDataStore>> map = dataStoreCache.getIn(path);
      if (map != null) {
        String aliasName = path.get(path.size - 1).toString();
        map.forEach((value, key) -> {
          boolean isExists = isStoreKey(aliasName, key);
          if (isExists) return false;
          if (value.has(STORE_KEY) && value.get(STORE_KEY).comboStore) list.push(key);
          return true;
        });
      }
      path = path.pop();
    }
    return list;
  }

  @JsIgnore
  public static AbstractDataStore createStore(String dataSource, String dataSourceAlias, String pageState,
          String embededParentAttribute, Record parentRecord) {
    AbstractDataStore store = AbstractDataStore.getDataStoreFromCache(dataSource, dataSourceAlias, pageState);
    if (store == null) {
      dataSourceAlias = StoreUtils.getDataSouceAliasName(dataSource, dataSourceAlias);
      store = StoreUtils.getDataStoreInstance(dataSource, dataSourceAlias);
      if (embededParentAttribute == null) {
        List<Object> path = StoreUtils.getPath(dataSource, dataSourceAlias, pageState);
        dataStoreCache = dataStoreCache.mergeIn(path, JsPlainObj.$jsPlainObj(STORE_KEY, store));
      }
    }
    return store;
  }

  @JsIgnore
  public static AbstractDataStore getDataStoreFromCache(String dataSource, String dataSourceAlias, String pageState) {
    if (dataSource == null)
      return null;
    dataSource = dataSource.trim();
    dataSourceAlias = StoreUtils.getDataSouceAliasName(dataSource, dataSourceAlias);
    return StoreUtils.getStoreByPath(dataStoreCache, StoreUtils.getPath(dataSource, dataSourceAlias, pageState));
  }

  /* Starts getStoreForItemData */
  @JsIgnore
  public static AbstractDataStore getStoreForItemData(io.cloudio.client.immutablejs.Map md, boolean initialization,
          String pageState, Record parentRecord, PlatformContext platform) {
    AbstractDataStore store = getStoreForItemDataInternal(md, initialization, pageState, parentRecord, platform);
    if (store != null) {
      store.platform = platform;
      if (!initialization) {
        if (store.firstTime) {
          store.init();
        }
        store.firstTime = false;
      }
    }
    return store;
  }

  @JsIgnore
  private static AbstractDataStore getStoreForItemDataInternal(io.cloudio.client.immutablejs.Map md,
          boolean initialization,
          String pageState, Record parentRecord, PlatformContext platform) {

    String itemType = itemType(md);
    String dataSourceAlias = dataSourceAlias(md);
    String dataSource = (String) md.get("dataSource");
    String comboDataSource = comboDataSource(md);
    String lovDataSource = lovDataSource(md);
    String itemId = itemId(md);
    String embededParentAttribute = (String) md.get("embededParentAttribute");
    if (embededParentAttribute != null) {
      if (parentRecord == null) {
        return null;
      }
      AbstractDataStore childStore = parentRecord.getChildStore(embededParentAttribute);
      if (childStore != null) {
        return childStore;
      }
    }
    // if (dataSource == null && comboDataSource != null) {
    // // Making stateName null for combobox dataSource.So that it's available
    // // globally.
    // pageState = null;
    // }

    List<Object> path = StoreUtils.getPath(dataSource, dataSourceAlias, pageState);
    if (useExistingDataSource(md)) {
      if (dataSourceAlias == null) {
        return null;
      }
      AbstractDataStore store = StoreUtils.getStoreByPath(dataStoreCache, path);
      if (!initialization) {
        if (store == null) {
          String title = "Invalid Datasource Alias";
          String msg = "No data store definition found for datasouce alias [" + dataSourceAlias + "]";
          Platform.get().showError("Invalid Datasource Alias", msg);
          DomGlobal.console.error(title, msg);
        } else {
          checkAndDoAutoQuery(store);
        }
      }
      if (store != null) {
        store.addUseExsistingDSItem(itemId);
      }
      return store;
    }

    if (dataSource == null && comboDataSource == null && lovDataSource == null) {
      return null;
    }
    String defaultWhereClause = defaultWhereClause(md);
    if (defaultWhereClause != null) {
      defaultWhereClause = defaultWhereClause.trim();
      if (defaultWhereClause.length() == 0) {
        defaultWhereClause = null;
      }
    }
    String orderByClause = orderByClause(md);
    String valueAttribute = valueAttribute(md);
    String displayAttribute = displayAttribute(md);
    boolean remoteComboFilter = remoteFilter(md);
    boolean autoQuery = autoQuery(md);
    if (embededParentAttribute != null) {
      autoQuery = false;
    }
    int maxRows = maxRows(md);

    StringBuilder keyBuilder = new StringBuilder();
    if (dataSource == null && comboDataSource != null) {
      if (valueAttribute == null || displayAttribute == null) {
        return null;
      }
      dataSource = comboDataSource;
      if (dataSourceAlias == null) {
        dataSourceAlias = comboDataSource
                + (valueAttribute + displayAttribute + StoreUtils.nvl(defaultWhereClause, "")
                        + StoreUtils.nvl(orderByClause, "")).hashCode();
      }
      if (!remoteComboFilter) {
        if (defaultWhereClause != null && defaultWhereClause.indexOf("#{") != -1) {
          autoQuery = false;
        } else {
          autoQuery = true;
        }
        if (maxRows < 200) {
          maxRows = 200;
        }
      } else {
        if (maxRows > 50) {
          maxRows = 50;
        }
      }
      if (autoQuery && "Y".equals(md.get("doNotPrefetch"))) {
        autoQuery = false;
      }
    } else {
      comboDataSource = null;
    }
    if (dataSource == null && lovDataSource != null) {
      dataSource = lovDataSource;
      autoQuery = false;
    } else {
      lovDataSource = null;
    }

    dataSource = dataSource.trim();
    if (dataSourceAlias == null || dataSourceAlias.trim().length() == 0) {
      dataSourceAlias = dataSource;
    } else {
      dataSourceAlias = dataSourceAlias.trim();
    }

    // DataStore store = getDataStoreFromCache(dataSource, dataSourceAlias);
    path = StoreUtils.getPath(dataSource, dataSourceAlias, pageState);
    AbstractDataStore store = StoreUtils.getStoreByPath(dataStoreCache, path);
    HashSet<String> pathsToUdate = null;
    AbstractDataStore destroyedStore = null;

    if (Platform.get().isDeveloperMode() && store != null && store.itemId.equals(itemId)) {
      if (store.md != md) {
        // TODO : Recreating a store instead of re-querying it. There is some
        // issue with md. It's not updating.
        if (StoreUtils.isStoreRecreationRequired(store.md, md) || StoreUtils.isRequeryRequired(store.md, md)) {
          removeStore(path);
          pathsToUdate = store.useExistingDataSourceItemPaths;
          destroyedStore = store;
          store.destroy();
          store = null;
        } else {
          store.md = md;
        }
      }
    } else if (!Platform.get().isDeveloperMode() && store != null && store.itemId.equals(itemId)) {
      // TODO: Need to check why we are not updating combodatasource
      if (store.md != md && dataSource != null && comboDataSource == null) {
        store.md = md;
      }
    }

    if (store != null) {
      // TODO: Need to remove combodatasource condition from below.
      if (dataSource != null && comboDataSource == null && store.itemId != null && !store.itemId.equals(itemId)) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are trying to setup a duplicate store definition\n\n");
        sb.append("[").append("Source State: ").append(store.pageState).append(", Datasource: ").append(dataSource)
                .append(", Datasource Alias: ").append(dataSourceAlias);
        sb.append(", \nOriginal Store Item Id : ").append(store.itemId).append(", Current Item Id: ").append(itemId);
        sb.append("]");

        String title = "Datastore Setup Issue";
        Platform.get().showError(title, sb.toString());
        DomGlobal.console.error(title, sb.toString());
      } else if (!initialization) {
        checkAndDoAutoQuery(store);
      }
      return store;
    }

    store = createStore(dataSource, dataSourceAlias, pageState, embededParentAttribute, parentRecord);
    store.platform = platform;
    if (embededParentAttribute != null) {
      store.embededStore = true;
    }
    if ("Y".equals(md.get("cacheResults"))) {
      store.cacheResults = true;
    }
    String parentDataSource = parentDataSource(md);
    store.pageState = pageState;
    store.md = md;
    store.parentDataSource = parentDataSource;
    store.defaultWhereClause = defaultWhereClause;
    store.request.whereClause = defaultWhereClause;
    store.request.orderBy = orderByClause;
    store.request.limit = maxRows;
    store.remoteComboFilter = remoteComboFilter;

    String executeCountSql = executeCountSql(md);
    if ("Y".equals(executeCountSql)) {
      store.request.params.set("executeCountSql", executeCountSql);
    }

    String executeDistinctSql = executeDistinctSql(md);
    if ("Y".equals(executeDistinctSql)) {
      store.request.params.set("distinct", executeDistinctSql);
    }

    if (isPivotGrid(itemType)) {
      store.request.isPivot = true;
    }

    store.itemId = itemId;
    keyBuilder.append(dataSource);
    keyBuilder.append(dataSourceAlias);
    keyBuilder.append(defaultWhereClause);
    keyBuilder.append(orderByClause);
    keyBuilder.append(maxRows);

    if (comboDataSource != null) {
      store.insertAllowed = false;
      store.updateAllowed = false;
      store.deleteAllowed = false;
      store.paged = true;
      store.raw = true;
      store.valueAttribute = valueAttribute;
      store.displayAttribute = displayAttribute;

      Array<String> select = JsArray.create(valueAttribute, displayAttribute);
      Array<String> mappingAttrs = StoreUtils.getSelectAttributesFromMapping(selectMapping(md));
      if (mappingAttrs != null) {
        select = select.concat(mappingAttrs);
      }
      store.request.select = select;
      store.request.distinct = "Y";
      store.comboStore = true;
    } else if (lovDataSource != null) {
      store.insertAllowed = false;
      store.updateAllowed = false;
      store.deleteAllowed = false;
      store.paged = false;
      store.raw = false;
      store.lovStore = true;
    } else {

      store.paged = !"N".equals(md.get("paged"));
      store.insertAllowed = insertAllowed(md);
      store.updateAllowed = updateAllowed(md);
      store.deleteAllowed = deleteAllowed(md);
      store.makeNewRecordsDirty = makeNewRecordsDirty(md);

      if (store.isProxyEnabled()) {
        store.insertAllowed = false;
        store.updateAllowed = false;
        store.deleteAllowed = false;
        store.paged = true;
        if (!isPivotGrid(itemType) && !"io.GoogleMap".equals(itemType) && !"io.BingMap".equals(itemType)
                && !"io.AggregateCard".equals(itemType)) {
          // TODO :Need to give support for Raw store for pivot.
          store.raw = true;
        }

      }
    }

    int defaultRowCountInt = defaultRowCount(md) != null ? defaultRowCount(md).intValue() : 0;
    if ("io.FormSearch".equals(itemType)) {
      store.insertAllowed = true;
      store.updateAllowed = true;
      autoQuery = false;
    }

    if (store.insertAllowed || store.updateAllowed || store.deleteAllowed) {
      store.raw = false;
      store.plain = false;
    }

    keyBuilder.append(store.raw);
    keyBuilder.append(store.plain);

    int key = keyBuilder.toString().hashCode();
    boolean refresh = false;
    if (store.key == -1 || store.key != key) {
      store.key = key;
      refresh = true;
    }

    if (pathsToUdate != null && pathsToUdate.size() > 0 && destroyedStore != null && !destroyedStore.embededStore) {
      platform.updateUseExistingDataSourceItems(pathsToUdate, store.dataSourceAlias);
    }

    if (autoQuery) {
      if (refresh || store.request.sessionId == null) {
        if (initialization) {
          // Querying the store when it's visible. Initialize flag will be true
          // if we are creating a store before rendering.
          // Same method will get call at the time of rendering. We will check
          // the doAutoQuery flag and fire the query there.
          store.doAutoQuery = true;
        } else {
          final AbstractDataStore s = store;
          // defer to avoid Cannot update during an existing state transition
          // (such as within `render`)
          Scheduler.get().scheduleDeferred(new ScheduledCommand() {
            @Override
            public void execute() {
              s.query().catch_(IOReactAPI.getIO()::handleCatchError);
            }
          });
        }
      }
    } else if (!store.embededStore && !store.initialized && defaultRowCountInt > 0 && store.insertAllowed) {
      for (int i = 0; i < defaultRowCountInt; i++) {
        store.createRecord(null, store.makeNewRecordsDirty);
      }
    } else if (store.embededStore) {
      List<Record> data = store.makeRecordsFromServerData(parentRecord.get(embededParentAttribute));
      store.records = data;
      store.orignialRecords = data;
      parentRecord.setChildStore(embededParentAttribute, store);
    }
    store.initialized = true;
    return store;
  }

  @JsIgnore
  private static void removeStore(List<Object> path) {
    dataStoreCache = dataStoreCache.deleteIn(path.push(STORE_KEY));
  }

  @JsIgnore
  public static void removeStore(Map<Object> md, String pageState) {
    String dataSourceAlias = dataSourceAlias(md);
    String dataSource = (String) md.get("dataSource");
    String lovDataSource = lovDataSource(md);
    if (dataSource == null && lovDataSource != null) {
      dataSource = lovDataSource;
    }
    if (dataSource == null) {
      return;
    }
    List<Object> path = StoreUtils.getPath(dataSource, dataSourceAlias, pageState);
    removeStore(path);
  }

  private Record baseRecordForLOV;
  public boolean busy = false;
  public boolean cacheResults = false;
  @JsIgnore
  private List<Object> columns = Immutable.List();
  boolean comboStore = false;
  public String currentFilter = null;
  protected Promise<Object> currentPromise;
  public int currentQueryHash = -1;
  public double currentRecordIndex = -1;

  public String dataSource;
  public String requestStringPrefix;
  public String dataSourceAlias;
  public String defaultWhereClause;
  private boolean deleteAllowed;

  ArrayList<AbstractDataStore> dependsOnStores;
  private String displayAttribute;
  private boolean doAutoQuery = false;
  boolean embededStore = false;
  public Record EMPTY_RECORD;
  public List<Record> filteredRecords = null;
  private List<Record> filteredRecordsFrom;
  @JsIgnore
  private boolean firstTime = true;
  protected long from;

  private DataEventBus<StringMap<Object>> headerFilters = new DataEventBus<StringMap<Object>>();
  private boolean initialized = false;
  private boolean insertAllowed;

  private String itemId;
  private int key = -1;
  boolean lovStore = false;
  public boolean makeNewRecordsDirty;
  protected Map<Object> md;

  protected String pageState;

  public String parentDataSource;
  ResolveCallbackFn pendinqQueryResolver;
  Object pivotGridState;
  public boolean plain = true;
  PlatformContext platform;
  Proxy proxy;
  StoreQueryCountMonitor queryCountMonitor = new StoreQueryCountMonitor();
  public boolean queryExecuted = false;
  public String queryMessage = "Fetching data...";
  public boolean raw = false;
  HashMap<Integer, Array<StringMap<Object>>> rawCache;
  static HashMap<Integer, Array<StringMap<Object>>> comboRawCache = new HashMap<Integer, Array<StringMap<Object>>>();
  static HashMap<Integer, Promise<Object>> comboRunningQueryHashPromise = new HashMap<Integer, Promise<Object>>();
  HashMap<Integer, List<Record>> recordCache;

  public boolean remoteComboFilter;

  protected int runningQueryHash = -1;
  public OrderedMap<Record> selectedRecordsMap = EMPTY_SELECTION;

  public Array<StringMap<Object>> testData = EMPTY_DATA;
  public List<Record> testRecords = EMPTY_RECORDS;
  private boolean updateAllowed;
  protected String url;
  private HashSet<String> useExistingDataSourceItemPaths = new HashSet<String>();
  public String uuidAttribute = null;
  private java.util.Map<String, ValidationFieldInfo> validationFields;
  private String valueAttribute;

  protected AbstractDataStore(String dataSource, String dataSourceAlias) {
    this.dataSource = dataSource;
    this.dataSourceAlias = dataSourceAlias;
    this.requestStringPrefix = dataSource + "_";
    request = RestAPIRequest.create();
    EMPTY_RECORD = new Record("EMPTY_RECORD");
    EMPTY_RECORD.store = this;
  }

  private void addUseExsistingDSItem(String itemId) {
    if (!embededStore) {
      useExistingDataSourceItemPaths.add(itemId);
    }
  }

  @JsIgnore
  public void addValidationField(String viewAttribute, ValidationFieldInfo value) {
    if (validationFields == null) {
      validationFields = new HashMap<String, ValidationFieldInfo>();
    }
    validationFields.put(viewAttribute, value);
  }

  public void applyQuickFilter() {
    this.quickFilter(currentFilter, null);
  }

  /*
   * This is also called from Transaction.js will resolve with the dirtyRecords
   * passed if we can proceed with save else rejects with the dirtyRecords
   * passed if the save must be aborted
   */
  public Promise<Object> beforeSaveAll(List<Record> dirtyRecords) {
    if (dirtyRecords.size == 0)
      return Promise.resolve(dirtyRecords);

    boolean hasErrors = false;
    Array<StringMap<Object>> validationErrors = JsArray.create();
    for (int i = 0; i < dirtyRecords.size; i++) {
      Record r = dirtyRecords.get(i);
      if (!r.doTrim()) {
        // Trim the values only at the time of saving #4337
        for (String key : r._map.toJS().keys().asList()) {
          Object value = r.get(key);
          if (value instanceof String) {
            value = ((String) value).trim();
            r = r.set(key, value);
          }
        }
      }
      if (!r.isValid()) {
        hasErrors = true;
        createValidationErrors(r, validationErrors);
      }
    }

    if (validationErrors.getLength() > 0) {
      Platform.get().showValidationFailures(validationErrors);
      return Promise.reject(new AbortError());
    }

    if (hasErrors) {
      Platform.get().showError("Save Aborted", "You must resolve all the validation errors before submiting it.");
      return Promise.reject(new AbortError());
    }

    return fireAndWait("Store.BeforeSave", dirtyRecords).then(result -> {
      if (result) {
        return Promise.resolve(dirtyRecords);
      } else {
        return Promise.reject(dirtyRecords);
      }
    });
  }

  private void bind() {
    for (AbstractDataStore store : dependsOnStores) {
      store.addListeners(this::handleDependStoreChange, "Record.Update", "Record.Delete", "Record.Change",
              "Store.AfterQuery", "Store.AfterClear", "Store.AfterCreate", "Store.AfterSave", "Store.Filter",
              "Store.AfterReset");
    }
  }

  private void bindToWhereClause() {
    unbind();
    if (defaultWhereClause != null && defaultWhereClause.indexOf("#{") != -1) {
      Array<String> aliases = platform.extractAliasesFromExpression(defaultWhereClause, null);
      int count = aliases.getLength();
      if (count > 0) {
        ensureDependsOnStores();
        String ds;
        for (int i = 0; i < count; i++) {
          ds = aliases.get(i);
          AbstractDataStore store = platform.getDataStore(ds, null);
          if (store == null) {
            platform.showError("Developer Error", "Invalid dataSource alias [" + ds
                    + "] specified in the default where clause: " + defaultWhereClause + " of " + this.dataSourceAlias);
            continue;
          }
          dependsOnStores.add(store);
        }
        bind();
      }
    }
  }

  protected boolean isComboCacheEnable() {
    return this.comboStore && !this.remoteComboFilter;
  }

  public boolean isAutoQueryEnabled() {
    return md != null ? "Y".equals(md.get("autoQuery")) : false;
  }

  public Promise<Object> cachedPromise(int queryHash, boolean force) {

    if ("test".equals(IOReactAPI.getIO().getNodeEnv())) {

      if (this.raw) {
        data = this.testData;
        fire("Store.AfterQuery", data);
        return Promise.resolve(this.testData);
      } else {
        records = this.testRecords;
        fire("Store.AfterQuery", records);
        return Promise.resolve(this.testRecords);
      }
    }

    if (this.runningQueryHash == queryHash && this.currentPromise != null) {
      return this.currentPromise;
    } else if (this.isComboCacheEnable() && comboRunningQueryHashPromise.containsKey(queryHash)) {
      IThenable<Object> _thenable = comboRunningQueryHashPromise.get(queryHash);
      _thenable.then(new ThenOnFulfilledCallbackFn<Object, Object>() {
        public IThenable<Object> onInvoke(Object cacheData) {
          data = (Array<StringMap<Object>>) cacheData;
          records = EMPTY_RECORDS;
          currentQueryHash = queryHash;
          fire("Store.AfterQuery", cacheData);
          return Promise.resolve(cacheData);
        }
      });

      this.currentPromise = Promise.resolve(_thenable);
      return this.currentPromise;
    }

    if (!force && currentQueryHash == queryHash) {
      // TODO: May have to just resolve the subset of data if offset > 0
      if (this.raw) {
        fire("Store.AfterQuery", data);
      } else {
        fire("Store.AfterQuery", records);
      }
      return this.currentPromise;
    }

    if (this.isComboCacheEnable() && !force) {
      Array<StringMap<Object>> cacheData = comboRawCache.get(queryHash);
      if (cacheData != null) {
        data = cacheData;
        records = EMPTY_RECORDS;
        currentQueryHash = queryHash;
        fire("Store.AfterQuery", cacheData);
        return Promise.resolve(cacheData);
      }
    } else if (cacheResults && !force) {
      ensureCache();
      if (this.raw) {
        Array<StringMap<Object>> cacheData = rawCache.get(queryHash);
        if (cacheData != null) {
          data = cacheData;
          records = EMPTY_RECORDS;
          currentQueryHash = queryHash;
          fire("Store.AfterQuery", cacheData);
          return Promise.resolve(cacheData);
        }
      } else {
        List<Record> cacheData = recordCache.get(queryHash);
        if (cacheData != null) {
          records = cacheData;
          data = EMPTY_DATA;
          currentQueryHash = queryHash;
          fire("Store.AfterQuery", cacheData);
          return Promise.resolve(cacheData);
        }
      }
    }
    String doNotMonitorQueryRequest = this.md.get("doNotMonitorQueryRequest");
    if (!"Y".equals(doNotMonitorQueryRequest) && !queryCountMonitor.offer(new Job())) {
      String title = "Query Limit Exceeded";
      StringBuilder sb = new StringBuilder();
      sb.append("You can not query same store more than ").append(StoreQueryCountMonitor.MAX_SIZE)
              .append(" times in a ").append(StoreQueryCountMonitor.MAX_INTERVAL_IN_SECONDS).append(" second.");
      sb.append("\nDatasource: ").append(dataSource).append("\nDatasource Alias: ").append(dataSourceAlias);
      Platform.get().showError(title, sb.toString(), true);
      return Promise.reject(new AbortError());
    }
    return null;
  }

  private Promise<Object> callProxy(final RestAPIRequest request, final boolean force, QueryContext queryContext) {
    if (pendinqQueryResolver != null) {
      pendinqQueryResolver.onInvoke(false);
      pendinqQueryResolver = null;
    }
    if (this.proxy == null) {
      return new Promise<Object>(new Promise.PromiseExecutorCallbackFn<Object>() {
        @Override
        public void onInvoke(ResolveCallbackFn<Object> resolve, RejectCallbackFn reject) {
          AbstractDataStore.this.pendinqQueryResolver = resolve;
        }
      }).then(result -> {
        if ((boolean) result) {
          return makeProxyCall(request, force, queryContext);
        } else {
          return Promise.resolve(false);
        }
      });
    } else {
      return makeProxyCall(request, force, queryContext);
    }
  }

  public Promise<Boolean> clear() {
    return this.isClearAllowed().then(result -> {
      if (result) {
        this.forceClear(true);
      }
      return Promise.resolve(result);
    });
  }

  public void clearAllFilters() {
    this.clearQuickFilter();
    this.clearHeaderFilters();
    this.clearRemoteQuickFilter();
    this.clearLocalFilters();
    fire("Store.AfterClearAllFilters", this);
  }

  public Promise<Boolean> clearAllFiltersWithPromise() {
    return this.isQueryAllowed(request, false).then(result -> {
      if (result) {
        this.clearAllFilters();
      }
      return Promise.resolve(result);
    });
  }

  /* Cache configs starts */
  private void clearCurrentQueryHashCache() {
    if (recordCache != null) recordCache.remove(currentQueryHash);
    if (rawCache != null) rawCache.remove(currentQueryHash);
  }

  public Record clearError(String attr) {
    Record record = this.getCurrentRecord();
    return record.clearError(attr, false);
  }

  public void clearHeaderFilters() {
    this.headerFilters.clearData();
  }

  public void clearQuickFilter() {
    this.currentFilter = null;
  }

  public void clearRemoteQuickFilter() {
    this.setRemoteQuickFilter(null);
  }

  private void clearSelectedRecords() {
    selectedRecordsMap = EMPTY_SELECTION;
  }

  public Promise<Object> clearSort() {
    return this.sort(null, null);
  }

  public void collapseAll() {
    List<Record> records = getRecords();
    double size = records.size;
    Record r;
    for (double i = size - 1; i >= 0; i--) {
      r = records.get(i);
      if (r.isExpanded()) r.collapse();
    }
    fire("Store.ExpandCollapse", getRecords());
  }

  public Record createRecord(StringMap<Object> o, boolean makeDirty) {
    return createRecordAtIndex(o, this.records.size, makeDirty);
  }

  public Record createDummyRecord(StringMap<Object> o) {
    return Record.create(this, o, false);
  }

  public Record createRecordAtIndex(StringMap<Object> o, Double index, boolean makeDirty) {
    if (!insertAllowed) {
      Platform.get().showError("Setup Issue", "You are not allowed to create a new record");
      return null;
    }
    Record record = Record.create(this, o, makeDirty);

    Record currentRecord = getCurrentRecord();
    this.records = this.records.insert(index.intValue(), record);
    if (this.filteredRecords != null) {
      if (index > this.filteredRecords.size) {
        index = this.filteredRecords.size;
      }
      this.filteredRecords = this.filteredRecords.insert(index.intValue(), record);
      if (index.doubleValue() <= this.currentRecordIndex) {
        this.currentRecordIndex++;
      }
    }

    setCurrentRecordIndexWithNewRecord(index, record, currentRecord).catch_(new HandlePromiseRejection());
    resetCurrentQueryHash(true);
    fire("Store.AfterCreate", record);
    return record;
  }

  public Record createRecordAtTop(StringMap<Object> o, boolean makeDirty) {
    return createRecordAtIndex(o, 0d, makeDirty);
  }

  public Promise<Object> createRecordWithPromise(StringMap<Object> o, Double index, boolean makeDirty) {
    return this.isCreateRecordAllowed(o).then(result -> {
      if (result instanceof Boolean && !((boolean) result)) {
        return Promise.reject(false);
      }
      Record record = this.createRecordAtIndex(o, index, makeDirty);
      if (md != null && "Y".equals(md.get("serverValidateOnCreate"))) {
        record = record.prepareForValidation("_INIT_");
        return this.serverValidate(record);
      }
      return Promise.resolve(record);
    });
  }

  private StringMap<Object> createValidationError(String viewAttribute, String errorMsg) {
    if (validationFields == null) {
      return null;
    }
    ValidationFieldInfo info = validationFields.get(viewAttribute);
    if (info != null) {
      StringMap<Object> error = JsStringMap.create();
      error.put("fieldLabel", info.getFieldLabel());
      error.put("message", errorMsg);
      error.put("itemId", info.getItemId());
      error.put("params", info.getParams());
      error.put("pageState", info.getPageState());
      return error;
    }
    return null;
  }

  private void createValidationErrors(Record r, Array<StringMap<Object>> validationErrors) {
    StringMap<String> errors = r.getErrors();
    if (r.isValid() || errors == null || errors.size() == 0) {
      return;
    }
    errors.forEach((value, key, maps) -> {
      StringMap<Object> e = createValidationError(key, value);
      if (e != null) {
        validationErrors.push(e);
      }
    });
  }

  private boolean continueDelete() {
    if (this.isDeleteAllowed()) {
      return true;
    }
    Platform.get().showError("Setup Issue!",
            "You are not allowed to delete a record on the datastore <b>" + this.dataSource + "</b>", true);
    return false;
  }

  public Record deleteCurrentRecord() {
    return deleteRecord(this.getCurrentRecord());
  }

  public Record deleteRecord(Record r) {
    if (r == null) {
      return null;
    }
    return deleteRecordAtIndex(indexOf(r));
  }

  public Record deleteRecordAtIndex(Double index) {
    if (!continueDelete()) {
      return null;
    }
    if (index == null || index.intValue() < 0 || index.doubleValue() >= records.size) {
      Platform.get().showError("Developer Error!", "Out Of Range: Can not delete record at " + index);
      return null;
    }
    Record r = getRecordAt(index);
    boolean fromDb = r.isFromDB();

    if (filteredRecords != null) {
      Record origRecord = filteredRecords.get(index);
      filteredRecords = filteredRecords.delete(index);
      records = records.delete(records.indexOf(origRecord));
    } else {
      records = records.delete(index);
    }
    deSelectRecord(r);
    r = r.prepareForDelete();
    if (fromDb) {
      // Maintaining the deleted record index in the same map.
      deletedRecords = deletedRecords.push(r);
    }
    resetCurrentQueryHash(true);
    fire("Record.Delete", r);

    if (index.doubleValue() == this.currentRecordIndex) {
      if (records.size <= index.intValue()) {
        if (records.size > 0) {
          this.setCurrentRecordIndex(records.size - 1);
        } else {
          this.currentRecordIndex = -1;
        }
      } else {
        this.setCurrentRecordIndexWithNewRecord(this.currentRecordIndex, this.getCurrentRecord(), r);
      }

    }

    return r;
  }

  public void deleteSelectedRecords() {
    if (!continueDelete()) {
      return;
    }
    this.getSelectedRecords().forEach((r, index) -> {
      this.deleteRecord(r);
      return true;
    });
  }

  /*
   * public void merge(JsPlainObj value) { try { Record record =
   * this.getCurrentRecord(); Record newRecord = record.merge(value);
   * updateRecordAtIndex(this.getRecords().indexOf(record), newRecord); } catch
   * (Throwable e) { Platform.get().handleException(e); } }
   */

  public void deSelectAll() {
    selectedRecordsMap = EMPTY_SELECTION;
    StringMap<Object> p = JsStringMap.create();
    p.put("size", selectedRecordsMap.size);
    fire("Store.RowSelectionChanged", p);
  }

  public void deSelectRecord(Record r) {
    if (selectedRecordsMap.has(r.uuid)) {
      selectedRecordsMap = selectedRecordsMap.delete(r.uuid);
      StringMap<Object> p = JsStringMap.create();
      p.put("size", selectedRecordsMap.size);
      fire("Store.RowSelectionChanged", p);
    }
  }

  public void destroy() {
    this.unbind();
    super.destroy();
  }

  private void ensureCache() {
    if (this.raw) {
      if (rawCache != null)
        return;
      rawCache = new HashMap<Integer, Array<StringMap<Object>>>();
    } else {
      if (recordCache != null)
        return;
      recordCache = new HashMap<Integer, List<Record>>();
    }
  }

  private void ensureDependsOnStores() {
    if (dependsOnStores == null)
      dependsOnStores = new ArrayList<AbstractDataStore>();
  }

  private void ensureFilterConfigs() {
    if (request.filterConfigs == null) {
      request.filterConfigs = JsArray.create();
    }
  }

  public void expandAll(String isLeafAttribute) {
    // This method should only be called from HeaderSortCell
    List<Record> records = getRecords();
    double size = records.size;
    Record r;
    for (double i = 0; i < size; i++) {
      r = records.get(i);
      if (!r.isExpanded() && !"Y".equals(r.get(isLeafAttribute))) {
        r.expand();
        // just expand one record so the grid gets re-rendered
        // and all the visible nodes get's expanded automatically
        // by the expandAll prop of the tree column
        break;
      }
    }
  }

  public List<Object> getColumnsForExport(Map<Object> item) {
    String itemType = item.get("itemType");
    if (hasColumns(itemType)) {
      List<Map<Object>> childrens = item.children();
      if ("io.CardTable".equals(itemType)) {
        getCardTableColumnsForExport(childrens);
      } else {
        getGridColumnsForExport(childrens);
      }
      return columns;
    }
    return null;
  }

  private String stringify(Object obj) {
    return JSON.stringify(obj, null, 0);
  }

  public String getPivotGridConfigurationWithData(Map<Object> item) {
    StringBuilder json = new StringBuilder("{");
    StringMap<StringMap<Object>> state = (StringMap<StringMap<Object>>) pivotGridState;
    StringMap<Object> store = state.get("store");

    json.append("\"columns\":").append(stringify(store.get("columns")));

    StringMap<Object> configuration = state.get("configuration");
    if (configuration != null && configuration.get("rows") != null) {
      json.append(",\"rowsSize\":").append(stringify(((List) configuration.get("rows")).size));
    }

    String noDrilldown = (String) item.get("noDrilldown");
    if (item.has("noDrilldown")) {
      json.append(",\"noDrilldown\":").append("\"" + noDrilldown + "\"");
    }
    json.append(",\"data\":").append(stringify(store.get("data")));

    json.append("}");
    return json.toString();
  }

  // Returns JSON Object form of an export config
  public JsPlainObj getExportConfig(Map<Object> item) {
    String itemType = item.get("itemType");
    if (hasColumns(itemType)) {
      getColumnsForExport(item);
      Map<Object> itemData = item.filter((value, key) -> {
        if (value instanceof String || value instanceof Double) {
          return true;
        }
        return false;
      });
      this.getRequest().itemData = itemData;
      if (columns.size > 0) {
        if (isPivotGrid(itemType)) {
          StringMap<StringMap<Object>> state = (StringMap<StringMap<Object>>) pivotGridState;
          this.getRequest().configuration = state.get("configuration");
        }
      }
    }

    JsPlainObj obj = JsPlainObj.$jsPlainObj("ds", this.dataSource, "columns", columns, "request",
            this.getRequest(), "printAllColumns", columns == null ? "Y" : "N", "itemType", itemType);
    return obj;
  }

  private static boolean isPivotGrid(String itemType) {
    return "io.PivotGrid".equals(itemType);
  }

  private boolean hasColumns(String itemType) {
    return "io.IOGrid".equals(itemType) || "io.Table".equals(itemType) || "io.CardTable".equals(itemType)
            || isPivotGrid(itemType);
  }

  private String getExportFileName(String fileName) {
    String _fileName = this.dataSource;
    if (fileName != null && fileName.trim().length() > 0) {
      _fileName = fileName;
    }
    return _fileName;
  }

  private Object getExportParamsJson(Map<Object> item, String itemType, boolean bulkExport) {
    Object paramJson = null;
    if (isPivotGrid(itemType)) {
      if (bulkExport) {
        StringMap<StringMap<Object>> state = (StringMap<StringMap<Object>>) pivotGridState;
        this.getRequest().configuration = state.get("configuration");
        this.getRequest().itemData = item.filter((value, key) -> {
          if ("defaultConfiguration".equals(key) || "children".equals(key)) {
            return false;
          }
          return true;
        });
      } else {
        paramJson = getPivotGridConfigurationWithData(item);
      }
    }
    return paramJson;
  }

  public void exportByItem(Map<Object> item, String type, String header, String custExcelTemplateCode,
          String fileName, boolean bulkExport, String skipTimezoneHeader, String hideReportInfoHeaders,
          JsPlainObj data) {
    String itemType = item.get("itemType");
    if (hasColumns(itemType)) {
      getColumnsForExport(item);
      if (columns.size > 0) {
        String _fileName = getExportFileName(fileName);
        Object paramJson = getExportParamsJson(item, itemType, bulkExport);
        RestAPIRequest requestCopy = this.getRequest().clone();
        requestCopy.data = requestCopy.data.merge(data);
        String pageCode = this.platform.getPageCode();
        String pageId = this.platform.getActualPageId();
        String itemId = item.get("itemId");
        Platform.get().export(this.dataSource, columns.toJSON(),
                requestCopy, _fileName, type, header, custExcelTemplateCode,
                itemType, paramJson, skipTimezoneHeader, hideReportInfoHeaders, pageCode, itemId, pageId);
      }
    }
  }

  public Object getExportToGoogleSheetConfig(Map<Object> item, JsPlainObj data,
          StringMap<Object> props, String fileName) {
    String itemType = item.get("itemType");
    Map<Object> md = (Map<Object>) props.get("md");
    String connectionCode = md.get("connectionCode");
    String googleDriveId = md.get("googleDriveId");
    String header = md.get("header");
    if (header == null) {
      header = this.getDataSource();
    }
    boolean bulkExport = "Y".equals((String) md.get("bulkExport"));
    if (connectionCode != null && connectionCode.trim().length() > 0 && googleDriveId != null
            && googleDriveId.trim().length() > 0 && hasColumns(itemType)) {
      getColumnsForExport(item);
      if (columns.size > 0) {
        String _fileName = getExportFileName(fileName);
        Object paramJson = getExportParamsJson(item, itemType, bulkExport);
        RestAPIRequest requestCopy = this.getRequest().clone();
        requestCopy.data = requestCopy.data.merge(data);
        Object object = JsHelper.createObject();
        JsHelper.setObjectProperty(object, "ds", this.dataSource);
        JsHelper.setObjectProperty(object, "columns", columns.toJSON());
        JsHelper.setObjectProperty(object, "request", requestCopy);
        JsHelper.setObjectProperty(object, "fileName", _fileName);
        JsHelper.setObjectProperty(object, "itemType", itemType);
        JsHelper.setObjectProperty(object, "paramJson", paramJson);
        JsHelper.setObjectProperty(object, "h", header);
        JsHelper.setObjectProperty(object, "connectionCode", connectionCode);
        JsHelper.setObjectProperty(object, "googleDriveId", googleDriveId);
        JsHelper.setObjectProperty(object, "custExcelTemplateCode", md.get("customExportTemplateCode"));
        JsHelper.setObjectProperty(object, "sid", platform.getSession().getSessionId());
        JsHelper.setObjectProperty(object, "printAllColumns", "N");
        JsHelper.setObjectProperty(object, "fileType", "GOOGLE");
        return object;
      }
    }
    return null;
  }

  protected Promise<Object> fetchChildren(Record r) {
    QueryContext queryContext = new QueryContext();
    queryContext.parent = r;
    queryContext.disableMask = true;
    queryContext.fromProxy = true;
    queryContext.skipQueryCheck = true;
    return this.query(this.request, false, queryContext);
  }

  public Object findValue(String key, Object value, String returnAttribute) {
    if (this.raw) {
      StringMap<Object> record = this.data.find(row -> IOCommonUtils.isEqual(row.get(key), value));
      if (record != null)
        return record.get(returnAttribute);
    } else {
      Record row = this.records.find((record, index) -> IOCommonUtils.isEqual(record.get(key), value));
      if (row != null)
        return row.get(returnAttribute);
    }
    return null;
  }

  // Fix for #2527. Sending a boolean parameter for avoiding clearing selected
  // records when local sort selected in grid.
  public void forceClear(boolean clearSelectedRecords) {
    if (data.getLength() > 0 || records.size > 0 || deletedRecords.size > 0) {
      data = EMPTY_DATA;
      this.request.offset = 0;
      hasMore = false;
      if (clearSelectedRecords) {
        clearSelectedRecords();
      }
      records = EMPTY_RECORDS;
      if (this.currentFilter == null) {
        filteredRecords = null;
      } else {
        filteredRecords = EMPTY_RECORDS;
      }

      deletedRecords = EMPTY_RECORDS;
      resetCurrentQueryHash(false);
      this.currentRecordIndex = -1;
      this.totalLength = records.size;
      fire("Store.AfterClear", null);
    }
  }

  public Record forceSetCurrentRecordIndex(double currentRecordIndex) {
    return setCurrentRecordIndexInternal(currentRecordIndex);
  }

  public Object get(String key) {
    Record record = this.getCurrentRecord();
    if (record == null) {
      Platform.get().showError("Developer Error", "Missing current record on store " + this.dataSourceAlias + "!");
      return null;
    }
    return record.get(key);
  }

  private Collection<StringMap<Object>> getAllHeaderFilters() {
    return headerFilters.values();
  }

  public Record getBaseRecordForLOV() {
    return this.baseRecordForLOV;
  }

  public List<Object> getAttributeColumns(List<Object> children) {
    children.forEach((c, i) -> {
      if (((Map<Object>) c).get("viewAttribute") != null) {
        attributeColumns = attributeColumns.push(c);
      } else if (((Map<Object>) c).get("children") instanceof List) {
        getAttributeColumns(((Map<Object>) c).get("children"));
      }
      return true;
    });
    return attributeColumns;
  }

  private void getCardTableColumnsForExport(List<Map<Object>> childrens) {
    columns = Immutable.List();
    if (childrens.size > 0) {
      childrens.forEach((child, value) -> {
        if ("io.CardTableColumn".equals(child.get("itemType"))) {

          // String viewAttribute = child.get("viewAttribute");
          if (!"N".equals(child.get("visible"))) {
            List<Object> children = child.get("children");
            attributeColumns = Immutable.List();
            List<Object> hasAttributeChildren = getAttributeColumns(children);

            if (hasAttributeChildren.size > 0) {
              Map<Object> firstChild = (Map<Object>) hasAttributeChildren.get(0);
              String viewAttribute = firstChild.get("viewAttribute");
              String itemType = firstChild.get("itemType");
              String alignment = firstChild.get("textAlign");
              String itemId = firstChild.get("itemId");

              String title = child.get("title");
              Object width = child.get("width");
              if (title == null) {
                title = StringUtil.toTitleCase(viewAttribute);
              }

              if (alignment == null) {
                if ("io.PNumber".equals(itemType)) {
                  alignment = "End";
                } else {
                  alignment = "Start";
                }
              }
              String format = child.get("format");
              boolean hasTime = false;
              if (format == null
                      && ("io.PDate".equals(itemType) || "io.DateField".equals(itemType))) {
                hasTime = child.get(TIME_SELECT) != null && !("None".equals(child.get(TIME_SELECT)));
                format = IOReactAPI.getIO().getDateFormat(format, hasTime);
              }
              Object column = JsPlainObj.$jsPlainObj("viewAttribute", viewAttribute, "title", title, "width", width,
                      "alignment", alignment, "format", format, "itemType", itemType, "hasTime", hasTime, "itemId",
                      itemId);
              columns = columns.push(column);
            }
          }
        }
        return true;
      });
    }
  }

  public String getCurrentFilter() {
    return currentFilter;
  }

  public Record getCurrentRecord() {
    if (this.getRecords().size > 0) {
      if (currentRecordIndex == -1) {
        currentRecordIndex = 0;
      }
      return this.getRecords().get(currentRecordIndex);
    } else {
      return null;
    }
  }

  public double getCurrentRecordIndex() {
    return currentRecordIndex;
  }

  public String getDataSource() {
    return dataSource;
  }

  public String getDataSourceAlias() {
    return dataSourceAlias;
  }

  public List<Record> getDeletedRecords() {
    return deletedRecords;
  }

  public List<Record> getDirtyRecords() {
    return this.records.filter((r, i) -> r.isDirty());
  }

  public String getDisplayAttritubeFromMapping(String lovMaping) {
    if (lovMaping != null && this.displayAttribute != null) {
      lovMaping = lovMaping.replace(" ", "");
      String[] lovMaps = lovMaping.split(COMMA_DELIMITER);
      String selectAttr = null, storeAttr = null;
      for (String lovMap : lovMaps) {
        String[] mapAttrs = lovMap.split("<");
        if (mapAttrs.length == 2) {
          storeAttr = mapAttrs[0];
          selectAttr = mapAttrs[1];
        } else if (mapAttrs.length == 3 && "@".equals(mapAttrs[0].trim())) {
          storeAttr = mapAttrs[0] + "<" + mapAttrs[1];
          selectAttr = mapAttrs[2];
        }
        if (this.displayAttribute.equals(selectAttr)) {
          return storeAttr;
        }
      }
    }
    return null;
  }

  private void getGridColumnsForExport(List<Map<Object>> childrens) {
    columns = Immutable.List();
    if (childrens.size > 0) {
      childrens.forEach((child, value) -> {
        String viewAttribute = child.get("viewAttribute");
        String itemType = child.get("itemType");
        if (!"N".equals(child.get("visible")) && (viewAttribute != null || "io.IOGridSwitchColumn".equals(itemType))) {
          Object width = child.get("width");
          if (width != null && (Double) width <= 0) {
            return true;
          }
          String title = child.get("title");
          String header1 = child.get("header1");
          String header2 = child.get("header2");
          String header3 = child.get("header3");
          if (title == null) {
            title = StringUtil.toTitleCase(viewAttribute);
          }
          String alignment = child.get("alignment");
          if (alignment == null) {
            if ("io.IOGridNumberColumn".equals(itemType) || "io.IOPivotGridNumberColumn".equals(itemType)) {
              alignment = "End";
            } else {
              alignment = "Start";
            }
          }
          String format = child.get("format");
          boolean hasTime = false;
          if (format == null
                  && ("io.IOGridDateColumn".equals(itemType) || "io.IOPivotGridDateColumn".equals(itemType))) {
            hasTime = child.get(TIME_SELECT) != null && !("None".equals(child.get(TIME_SELECT)));
            format = IOReactAPI.getIO().getDateFormat(format, hasTime);
          }
          String itemId = child.get("itemId");
          JsPlainObj column = JsPlainObj.$jsPlainObj("viewAttribute", viewAttribute, "title", title, "width", width,
                  "alignment", alignment, "format", format, "itemType", itemType, "hasTime", hasTime, "itemId",
                  itemId, "header1", header1, "header2", header2, "header3", header3);
          if ("io.IOGridSwitchColumn".equals(itemType)) {
            List<Map<Object>> children = child.get("children");
            for (int i = 0; i < children.size; i++) {
              Map<Object> c = children.get(i);
              c = c.set("caseExp", c.get("case"));
              children = children.set(i, c);
            }
            JsPlainObj obj = JsPlainObj.$jsPlainObj("expression", child.get("expression"), "children",
                    children);
            column = column.merge(obj);
          }
          columns = columns.push(column);
        }
        return true;
      });
    }
  }

  public StringMap<Object> getHeaderFilter(String attribute) {
    return headerFilters.get(attribute);
  }

  public boolean hasHeaderFilters() {
    return !headerFilters.isEmpty();
  }

  private Set<String> getHeaderFilterAttributes() {
    return headerFilters.keySet();
  }

  public StringMap<StringMap<Object>> getHeaderFilterJSON() {
    if (headerFilters.isEmpty()) {
      return null;
    }
    StringMap<StringMap<Object>> json = JsStringMap.create();
    for (String key : headerFilters.keySet()) {
      json.put(key, headerFilters.get(key));
    }
    return json;
  }

  public void restoreHeaderFilterJSON(StringMap<StringMap<Object>> json) {
    this.clearHeaderFilters();
    if (json != null) {
      json.forEach((value, key, map) -> {
        this.setHeaderFilter(key, value);
      });
    }
  }

  /*
   * This is also called from Transaction.js
   */
  public abstract Promise<Object> getOnError(Object reason, boolean validate);

  /*
   * This is also called from Transaction.js
   */
  public abstract ThenOnFulfilledCallbackFn<Object, List<Record>> getOnFulfilled(final List<Record> dirtyRecords,
          final double from, boolean validate);

  /*
   * This is called from Transaction.js
   */

  public void onFullFilledCacheRecords(final List<Record> dirtyRecords, final Object json, final Record parentRecord,
          final double from) {
    try {
      Array<StringMap<Object>> data = (Array<StringMap<Object>>) json;
      // long to = new Date().getTime();
      Array<Record> array = JsArray.create();
      Array<Record> deletedArray = JsArray.create();
      Array<Record> insertedArray = JsArray.create();
      Array<Record> updatedArray = JsArray.create();
      final SaveStatus status = new SaveStatus();
      boolean activeParentRecord = false;
      if (data.getLength() > 0) {
        // data.get(0).put("wire",
        // new Double(to - from - Double.parseDouble((String)
        // data.get(0).get("_elapsed"))).doubleValue());
        // IOReactAPI.getIO().recentSQLs().processPost(data, dataSourceAlias,
        // pageState);
        deletedRecords = EMPTY_RECORDS;
        if (parentRecord != null) {
          final StoreData storeData = parentRecord.getChildCache(dataSourceAlias);
          if (storeData != null && storeData.records != null) {
            List<Record> cachedRecords = storeData.records;
            List<Record> newCachedRecords = storeData.records.withMutations(mutableRecords -> {
              dirtyRecords.forEach((record, index) -> {
                if (record.isDelete()) {
                  deletedArray.push(record);
                  status.deleteCount++;
                  return true;
                }
                if (record.isInsert()) {
                  insertedArray.push(record);
                  status.insertCount++;
                } else {
                  updatedArray.push(record);
                  status.updateCount++;
                }
                double rindex = cachedRecords.indexOf(record.getInner());

                Record savedRecord = record.commit(Immutable.Map(data.get((int) index)));
                array.push(savedRecord);
                if (rindex != -1) {
                  mutableRecords.set(rindex, savedRecord);
                } else {
                  // this record that is being save is not part of the store...
                  // //
                  // could be programmatic store
                }
                return true;
              });
            });
            storeData.records = newCachedRecords;
            parentRecord.putChildCache(dataSourceAlias, storeData);
            if (parentRecord.getInner() == parentRecord.getStore().getCurrentRecord()) {
              this.records = newCachedRecords;
              this.orignialRecords = newCachedRecords;
              activeParentRecord = true;
            }
          }
        }
      } else {
        // IOReactAPI.getIO().recentSQLs().processPost(data, dataSourceAlias,
        // pageState);
      }
      if (activeParentRecord) {
        resetCurrentQueryHash(true);
        List<Record> savedRecords = Immutable.List(array);
        status.savedRecords = savedRecords;
        List<Record> insertedRecords = Immutable.List(insertedArray);
        status.insertedRecords = insertedRecords;
        List<Record> updatedRecords = Immutable.List(updatedArray);
        status.updatedRecords = updatedRecords;
        List<Record> deletedRecords = Immutable.List(deletedArray);
        status.deletedRecords = deletedRecords;
        fire("Store.AfterSave", status);
      }

    } finally {
      Platform.decreaseBusyCounter();
      String maskPageOnPost = this.md.get("maskPageOnPost");
      if ("Y".equals(maskPageOnPost)) {
        Platform.decreaseMaskCounter();
      }
      Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "maskPage",
              Platform.maskCounter()));
    }

  }

  public String getPageState() {
    return pageState;
  }

  public String getParentDataSource() {
    return parentDataSource;
  }

  public Object getPivotGridState() {
    return this.pivotGridState;
  }

  public Array<StringMap<Object>> getRawData() {
    return data;
  }

  public Record getRawRecord(int index) {
    Record r = null;
    if (index < data.getLength()) {
      r = Record.fromObject(AbstractDataStore.this, data.get(index));
      r.setStatus(Record.Status.Query, true);
    }
    return r;
  }

  public List<Record> getRawRecords() {
    return Immutable.List(data.map(row -> {
      Record r = Record.fromObject(AbstractDataStore.this, row);
      r.setStatus(Record.Status.Query, true);
      return r;
    }));
  }

  public Record getRecordAt(double index) {
    return getRecords().get(index);
  }

  public List<Record> getRecords() {
    return filteredRecords != null ? filteredRecords : records;
  }

  @JsProperty
  public String getRemoteQuickFilter() {
    return remoteQuickFilter;
  }

  public RestAPIRequest getRequest() {
    return request;
  }

  private String getRoleCode() {
    String roleCode = Session.get().getValue("roleCode");
    if (roleCode == null && IOReactAPI.getIO().getStateService().current() != null) {
      JsStringMap md = JsHelper.getObjectProperty(IOReactAPI.getIO().getStateService().current(), "md");
      if (md != null) {
        roleCode = JsHelper.getObjectProperty(md, "roleCode");
      }
    }
    return roleCode;
  }

  public List<Record> getSelectedRecords() {
    return selectedRecordsMap.toList();
  }

  public double getSelectedRecordsSize() {
    return selectedRecordsMap.size;
  }

  @JsProperty(name = "md")
  public Map<Object> getStoreMd() {
    return md;
  }

  public HashSet<String> getUseExistingDataSourceItemIds() {
    return useExistingDataSourceItemPaths;
  }

  public String getUuidAttribute() {
    return uuidAttribute;
  }

  private Object handleDependStoreChange(String event, Object source) {
    try {
      Array<Object> params = JsArray.create();
      String w = platform.parseWhereClause(defaultWhereClause, params, this, null);
      if (w != this.defaultWhereClause) {
        updateWhereClauseParams(event, w, params, source);
      }
    } catch (Exception e) {
      this.platform.showError("Developer Error", e.getMessage());
    }
    return true;
  }

  public boolean hasFilters() {
    return (this.currentFilter != null && this.currentFilter.length() > 0)
            || (this.remoteQuickFilter != null && this.remoteQuickFilter.length() > 0) || !this.headerFilters.isEmpty();
  }

  public double indexOf(Record r) {
    if (r.hasInner()) {
      return this.getRecords().indexOf(r.getInner());
    }
    return this.getRecords().indexOf(r);
  }

  private void init() {
    bindToWhereClause();
  }

  protected void insertChildrenInternal(Record record, List<Record> data) {
    Record r = record;
    double index = record.children.size - data.size;
    if (index != 0) {
      r = record.children.get(index - 1);
    }
    index = indexOf(r);
    List<Record> head = records.slice(0d, index + 1);
    List<Record> tail = records.slice(index + 1, records.size);
    this.records = head.concat(data).concat(tail);
    if (record.children == data) {
      data.forEach((rr, i) -> {
        if (rr.isExpanded()) {
          this.insertChildrenInternal(rr, rr.children);
        }
        return true;
      });
    }
  }

  protected void insertSingleChildInternal(Record parent, Record child, double insertAtIndex) {
    double index = indexOf(parent);
    this.records = records.insert(index + 1 + insertAtIndex, child);
  }

  public boolean isAllRecordsSelected() {
    return selectedRecordsMap.size > 0 && selectedRecordsMap.size == this.getRecords().size;
  }

  /*
   * will resolve the resulting records when success else resolve false
   */
  private Promise<Boolean> isClearAllowed() {
    if (data.getLength() == 0 && records.size == 0 && deletedRecords.size == 0) {
      // empty store
      return Promise.resolve(true);
    }
    StringMap<Object> props = JsStringMap.create();
    props.put("urlChanged", this.url != null && !this.url.equals(Window.Location.getHash()));
    return fireAndWait("Store.BeforeClear", props);
  }

  private Promise<Object> isCreateRecordAllowed(StringMap<Object> o) {
    return fireAndCollect("Store.BeforeCreateRecord", o);
  }

  @JsProperty
  public boolean isDeleteAllowed() {
    return deleteAllowed;
  }

  public boolean isDirty() {
    return getDirtyRecords().size > 0 || getDeletedRecords().size > 0;
  }

  public boolean hasDirtyCachedChildren() {
    return this.records.find((r, i) -> r.hasDirtyCachedChildren()) != null;
  }

  public boolean isFiltered() {
    return filteredRecords != null && filteredRecords.size > 0;
  }

  @JsProperty
  public boolean isInsertAllowed() {
    return insertAllowed;
  }

  public boolean isPaged() {
    return paged;
  }

  public boolean isPaginationPending() {
    return paginationPending;
  }

  public boolean isProxyEnabled() {
    boolean b = false;
    String itemType = itemType(this.md);

    switch (itemType) {
    case "io.MultiSeriesChart":
    case "io.Gauges":
    case "io.BarChart":
    case "io.XYChart":
    case "io.MultiLevelPieChart":
    case "io.PivotGrid":
    case "io.GoogleMap":
    case "io.CalendarHeatmap":
    case "io.HeatMapChart":
    case "io.BingMap":
    case "io.AggregateCard":
    case "io.ZoomLineChart":
    case "io.WaterfallChart":
    case "io.TreeMapChart":
      b = true;
      break;
    default:
      b = false;
      break;
    }
    return b;
  }

  @SuppressWarnings("unchecked")
  private Promise<Object> processTriggerBeforeQuery(StringMap<Object> props, String action) {
    props.put("md", this.md);
    props.put("platform", this.platform);
    props.put("dataStore", this);
    props.put("record", this.getCurrentRecord());
    props.put("row", JsStringMap.create());
    return IOReactAPI.getIO().processChildTriggers(props, action).then(result -> {
      StringMap<Object> request = (StringMap<Object>) props.get("request");
      StringMap<Object> data = (StringMap<Object>) request.get("data");
      StringMap<Object> row = (StringMap<Object>) props.get("row");
      data.merge(row);
      return Promise.resolve(props);
    }).catch_(err -> {
      return Promise.resolve(false);
    });
  }

  private Promise<Object> executeTiggersBeforeQuery(StringMap<Object> props) {
    this.md.get("itemType");
    String itemType = itemType(this.md);

    switch (itemType) {
    case "io.IOGridLOVColumn":
    case "io.LOV":
    case "io.MultiSelectLOV":
    case "io.IOGridMultiSelectLOVColumn":
      return processTriggerBeforeQuery(props, "io.TriggerBeforeLOVQuery");
    case "io.Select":
    case "io.IOGridSelectColumn":
    case "io.IOSearchAttribute":
      return processTriggerBeforeQuery(props, "io.TriggerBeforeSelectQuery");
    case "io.DataStore":
    case "io.CombiChild":
      return processTriggerBeforeQuery(props, "io.TriggerBeforeQuery");      
    default:
      break;
    }
    return Promise.resolve(props);
  }

  public Promise<Boolean> isQueryAllowed(final RestAPIRequest r, final boolean force) {
    StringMap<Object> props = JsStringMap.create();
    props.put("request", r);
    props.put("force", force);
    props.put("urlChanged", this.url != null && !this.url.equals(Window.Location.getHash()));
    return executeTiggersBeforeQuery(props).then(result -> {
      if (result instanceof Boolean && !((boolean) result)) {
        return Promise.resolve(false);
      } else {
        return fireAndWait("Store.BeforeQuery", result);
      }
    });
  }

  public boolean isRecordSelected(Record r) {
    return selectedRecordsMap.has(r.uuid);
  }

  @JsProperty
  public boolean isUpdateAllowed() {
    return updateAllowed;
  }

  public void makeEditable() {
    this.insertAllowed = true;
    this.updateAllowed = true;
    this.deleteAllowed = true;
    this.plain = false;
    this.raw = false;
    this.data = EMPTY_DATA;
  }

  private Promise<Object> makeProxyCall(final RestAPIRequest request, boolean force, QueryContext queryContext) {
    if (this.proxy != null) {
      return this.proxy.execute(request, force, queryContext);
    } else {
      return Promise.resolve(true);
    }
  }

  private Array<Record> populateArray(Array<Record> array, Array<StringMap<Object>> responseData) {
    Array<Record> thisArray = JsArray.create();
    responseData.forEachElem(r -> {
      Array<StringMap<Object>> children = null;
      if (r.hasKey("_children")) {
        children = (Array<StringMap<Object>>) r.get("_children");
        r.remove("_children");
      }
      Record record = Record.fromObject(AbstractDataStore.this, r);
      record.setStatus(Record.Status.Query, true);
      array.push(record);
      thisArray.push(record);
      if (children != null) {
        Array<Record> childArray = populateArray(array, children);
        childArray.forEachElem(c -> {
          c.setTreeNodeParent(record);
        });
        record.children = Immutable.List(childArray);
        record.setExpanded(true);
      }
    });
    return thisArray;
  }

  public List<Record> makeRecordsFromServerData(Array<StringMap<Object>> responseData) {
    if (responseData == null) {
      return EMPTY_RECORDS;
    }
    List<Record> data;
    if (responseData.getLength() > 0) {
      Array<Record> array = JsArray.create();
      populateArray(array, responseData);
      data = Immutable.List(array);
    } else {
      data = EMPTY_RECORDS;
    }
    return data;
  }

  public Record merge(StringMap<Object> map) {
    Record record = this.getCurrentRecord();
    if (record == null) {
      Platform.get().showError("Developer Error", "Missing current record on store " + this.dataSourceAlias + "!");
      return null;
    }
    return this.mergeRecord(record, map);
  }

  public Record mergeRecord(Record r, StringMap<Object> map) {
    if (r == null) {
      Platform.get().showError("Developer Error", "Missing current record on store " + this.dataSourceAlias + "!");
      return null;
    }
    Record newRecord = null;
    Record record = r.getInner();
    if (record != r) {
      Console.warn("Using an old record to merge with", map);
    }
    try {
      newRecord = record.merge(map);
    } catch (Throwable e) {
      Platform.get().handleException(e);
    }
    return newRecord;
  }

  @JsMethod
  public Promise<Object> next() {
    if (!this.hasMore || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    this.request.offset = this.request.offset + this.request.limit;
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  @JsMethod
  public Promise<Object> first() {
    if (this.request.offset <= 0 || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    this.request.offset = 0;
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  @JsMethod
  public Promise<Object> last() {
    if (!this.hasMore || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    this.request.offset = (int) (this.totalLength - (this.totalLength % this.request.limit == 0 ? this.request.limit
            : this.totalLength % this.request.limit));
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  @JsMethod
  public Promise<Object> gotoOffset(int offset) throws Throwable {
    if (this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    this.request.offset = offset;
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  @JsMethod
  public Promise<Object> prev() {
    if (this.request.offset <= 0 || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    int newOffset = this.request.offset - this.request.limit;
    this.request.offset = newOffset <= 0 ? 0 : newOffset;
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  public List<Record> populateStoreWithStaticData(Array<StringMap<Object>> responseData) {
    this.forceClear(true);
    this.plain = true;
    records = this.makeRecordsFromServerData(responseData);
    orignialRecords = records;
    this.hasMore = false;
    if (currentFilter != null) {
      applyQuickFilter();
    }
    return records;
  }

  protected void prepareForPost(Array<StringMap<Object>> list) {
    list.get(0).put("sessionId", Session.get().getSessionId());
    list.get(0).put("dataSource", getDataSource());
    String rc = StoreUtils.getRoleCode();
    if (rc != null) {
      list.get(0).put("_rc", rc);
      String pageId = platform.getActualPageId();
      if (pageId != null) {
        list.get(0).put("_puid", pageId);
      }
    }
  }

  void handleMultiSelectLOVFilters() {
    String valueAttribute = this.md.get("valueAttribute");

    if (valueAttribute != null) {
      String delimeter = this.md.get("delimeter");
      if (delimeter == null) {
        delimeter = COMMA_DELIMITER;
      }
      StringMap<Object> filter = this.getHeaderFilter(valueAttribute);
      StringBuilder _fv = new StringBuilder();

      if (filter != null) {
        String value = (String) filter.get("value");
        if (value != null && value.length() > 0) {
          String[] values = value.split(delimeter);
          for (String _v : values) {
            if (_v != null && _v.trim().length() > 0) {
              if (_fv.length() > 0) {
                _fv.append(TILDE_DELIMITER);
              }
              _fv.append(_v.trim()).append(PERCENT_DELIMITER);
            }
          }
        }
      }
      request.data.set(valueAttribute, _fv.length() > 0 ? _fv.toString() : null);

      // Remove value attribute from header filter
      if (request.filterConfigs != null && request.filterConfigs.getLength() > 0) {
        request.filterConfigs = request.filterConfigs.filter(obj -> {
          return !obj.get("field").equals(valueAttribute);
        });
      }
    }
  }

  void prepareRequestForQuery(boolean resetOffset) {
    if (request.whereClause != null && request.whereClause.trim().length() == 0) {
      request.whereClause = null;
    }
    if (resetOffset) {
      this.request.offset = 0;
    }
    request.sessionId = Session.get().getSessionId();
    String rc = getRoleCode();
    if (rc != null) {
      request._rc = rc;
    }
    String pageId = platform.getActualPageId();
    if (pageId != null) {
      request._puid = pageId;
    }
    prepareWhereClauseForFilters();
    if (this.md != null && "io.MultiSelectLOV".equals(this.md.get("itemType"))) {
      handleMultiSelectLOVFilters();
    }
  }

  private void prepareWhereClauseForFilters() {
    JsHelper.removeProperty(request, "filterConfigs");
    prepareWhereClauseForHeaderFilters();
    prepareWhereClauseForIOSearchFilters();
  }

  private void prepareWhereClauseForHeaderFilters() {
    Collection<StringMap<Object>> headerFilterConfigs = this.getAllHeaderFilters();
    if (headerFilterConfigs != null && !headerFilterConfigs.isEmpty()) {
      ensureFilterConfigs();
      headerFilterConfigs.forEach(fc -> {
        request.filterConfigs.push(fc);
      });
    }
  }

  private void prepareWhereClauseForIOSearchFilters() {
    if (ioSearchFilterConfigs != null && ioSearchFilterConfigs.getLength() > 0) {
      ensureFilterConfigs();
      ioSearchFilterConfigs.forEachElem(fc -> {
        request.filterConfigs.push(fc);
      });
    }
  }

  @JsMethod
  Promise<Object> previous() {
    if (this.request.offset <= 0 || !this.paged || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    int offset = this.request.offset - this.request.limit;
    if (offset < 0) {
      offset = 0;
    }
    this.request.offset = offset;
    return this.queryWithResetOffset(this.request, false, false, null).then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  public void processComboboxMapping(String lovMaping, Record record, StringMap<Object> lovRow) {
    if (lovMaping != null) {
      lovMaping = lovMaping.replace(" ", "");
      String[] lovMaps = lovMaping.split(COMMA_DELIMITER);
      for (String lovMap : lovMaps) {
        String[] mapAttrs = lovMap.split("<");
        if (mapAttrs.length == 2) {
          mapAttrs[0] = mapAttrs[0].trim();
          mapAttrs[1] = mapAttrs[1].trim();
          if (lovRow == null) {
            if (record.get(mapAttrs[0]) != null) {
              record = record.set(mapAttrs[0], null);
            }
          } else {
            record = record.set(mapAttrs[0], lovRow.get(mapAttrs[1]));
          }
        } else if (mapAttrs.length == 3 && "@".equals(mapAttrs[0].trim())) {
          mapAttrs[0] = mapAttrs[0].trim();
          mapAttrs[1] = mapAttrs[1].trim();
          mapAttrs[2] = mapAttrs[2].trim();

          if (lovRow == null) {
            if (record.get(mapAttrs[0] + "<" + mapAttrs[1]) != null) {
              record = record.set(mapAttrs[0] + "<" + mapAttrs[1], null);
            }
          } else {
            record = record.set(mapAttrs[0] + "<" + mapAttrs[1], lovRow.get(mapAttrs[2]));
          }
        } else {
          Platform.get().showError("Setup Issue", "Invalid select mapping [" + lovMaping + "]");
        }
      }
    }
  }

  public void processComboboxMappingForMultipleRows(String lovMaping, Record record, StringMap<Object>[] lovRow) {
    if (lovMaping != null) {
      lovMaping = lovMaping.replace(" ", "");
      String[] lovMaps = lovMaping.split(COMMA_DELIMITER);
      for (String lovMap : lovMaps) {
        String[] mapAttrs = lovMap.split("<");
        if (mapAttrs.length == 2) {
          mapAttrs[0] = mapAttrs[0].trim();
          mapAttrs[1] = mapAttrs[1].trim();
          if (lovRow == null) {
            if (record.get(mapAttrs[0]) != null) {
              record = record.set(mapAttrs[0], null);
            }
          } else {
            String mapAttrValue = "";
            for (StringMap<Object> row : lovRow) {
              if (mapAttrValue.trim().length() > 0) {
                mapAttrValue += ";";
              }
              mapAttrValue += row.get(mapAttrs[1]);
            }
            record = record.set(mapAttrs[0], mapAttrValue);
          }
        } else if (mapAttrs.length == 3 && "@".equals(mapAttrs[0].trim())) {
          mapAttrs[0] = mapAttrs[0].trim();
          mapAttrs[1] = mapAttrs[1].trim();
          mapAttrs[2] = mapAttrs[2].trim();

          if (lovRow == null) {
            if (record.get(mapAttrs[0] + "<" + mapAttrs[1]) != null) {
              record = record.set(mapAttrs[0] + "<" + mapAttrs[1], null);
            }
          } else {
            String mapAttrValue = "";
            for (StringMap<Object> row : lovRow) {
              if (mapAttrValue.trim().length() > 0) {
                mapAttrValue += ";";
              }
              mapAttrValue += row.get(mapAttrs[2]);
            }
            record = record.set(mapAttrs[0] + "<" + mapAttrs[1], mapAttrValue);
          }
        } else {
          Platform.get().showError("Setup Issue", "Invalid select mapping [" + lovMaping + "]");
        }
      }
    }
  }

  @JsIgnore
  public Promise<Object> query() {
    return this.query(this.request, false);
  }

  @JsIgnore
  public Promise<Object> query(RestAPIRequest r, final boolean force) {
    return this.query(r, force, null);
  }

  public Promise<Object> query(RestAPIRequest r, final boolean force, QueryContext queryContext) {
    if (r == null) {
      r = this.request;
    }
    if (isProxyEnabled() && (queryContext == null || !queryContext.fromProxy)) {
      return callProxy(r, force, queryContext);
    }

    return queryWithResetOffset(r, force, true, queryContext);
  }

  public abstract Promise<Object> queryContinue(RestAPIRequest r, boolean force, boolean resetOffset,
          QueryContext queryContext);

  private Promise<Object> queryWithResetOffset(final RestAPIRequest r, final boolean force, final boolean resetOffset,
          QueryContext queryContext) {
    return this.isQueryAllowed(r, force).then(result -> {
      if (result) {
        return queryContinue(r, force, resetOffset, queryContext).then(queryResult -> {
          StringMap<Object> props = JsStringMap.create();
          props.put("result", queryResult);
          props.put("force", force);
          props.put("urlChanged", this.url != null && !this.url.equals(Window.Location.getHash()));
          executeTiggersAfterQuery(props);
          return Promise.resolve(queryResult);
        });
      } else {
        return Promise.resolve(false);
      }
    });
  }

  private Promise<Object> executeTiggersAfterQuery(StringMap<Object> props) {
    this.md.get("itemType");
    String itemType = itemType(this.md);

    switch (itemType) {
    case "io.Select":
    case "io.IOGridSelectColumn":
      return processTriggerAfterQuery(props, "io.TriggerAfterSelectQuery");
    case "io.DataStore":
      return processTriggerAfterQuery(props, "io.TriggerAfterQuery");
    default:
      break;
    }
    return Promise.resolve(props);
  }

  private Promise<Object> processTriggerAfterQuery(StringMap<Object> props, String action) {
    props.put("md", this.md);
    props.put("platform", this.platform);
    props.put("dataStore", this);
    props.put("records", this.getRecords());
    props.put("record", this.getCurrentRecord());
    return IOReactAPI.getIO().processChildTriggers(props, action).then(result -> Promise.resolve(props))
            .catch_(IOReactAPI.getIO()::handleCatchError);
  }

  public List<Record> quickFilter(String filter, Array<String> attributes) {
    if (filter == null || "".equals(filter)) {
      this.currentFilter = null;
      this.filteredRecords = null;
      fire("Store.Filter", this.records);
      return this.records;
    }
    if (filter != null) {
      filter = filter.toLowerCase();
    }
    if (this.currentFilter == filter && filteredRecordsFrom == this.records) {
      return this.filteredRecords;
    }
    this.currentFilter = filter;
    this.filteredRecords = this.records.filter((r, idx) -> r.filter(this.currentFilter, attributes));
    this.filteredRecordsFrom = this.records;
    fire("Store.Filter", this.filteredRecords);
    return this.filteredRecords;
  }

  public void clearLocalFilters() {
    this.filteredRecords = null;
    fire("Store.Filter", this.filteredRecords);
  }

  public List<Record> filterRecordsLocally() {
    this.filteredRecords = this.records;
    // headerFilters are empty when we clear from UI
    if (headerFilters.isEmpty()) {
      this.filteredRecords = null;
    } else {
      headerFilters.keySet().forEach(key -> {
        this.filteredRecords = this.filteredRecords.filter((r, idx) -> r.filterlocal(headerFilters.get(key), key));
      });
      this.filteredRecordsFrom = this.records;
    }
    fire("Store.Filter", this.filteredRecords);
    return this.filteredRecords;
  }

  public Promise<Object> refresh() {
    return this.query(this.request, true);
  }

  public void registerProxy(Proxy proxy) {
    this.proxy = proxy;
    if (pendinqQueryResolver != null) {
      pendinqQueryResolver.onInvoke(true);
      pendinqQueryResolver = null;
    }
  }

  protected void removeChildren(Record r) {
    double start = indexOf(r);
    Record lastChild = r.getLastChildRecordRecursive();
    double end = indexOf(lastChild);
    List<Record> head = records.slice(0d, start + 1);
    List<Record> tail = records.slice(end + 1, records.size);
    this.records = head.concat(tail);
  }

  public void removeRecord(Record record) {
    double index = this.indexOf(record);
    if (index == -1) {
      return;
    }

    if (filteredRecords != null) {
      Record origRecord = filteredRecords.get(index);
      filteredRecords = filteredRecords.delete(index);
      records = records.delete(records.indexOf(origRecord));
    } else {
      records = records.delete(index);
    }
    deSelectRecord(record);
    resetCurrentQueryHash(true);
    if (index == this.currentRecordIndex) {
      if (records.size <= index) {
        if (records.size > 0) {
          this.setCurrentRecordIndex(records.size - 1);
        } else {
          this.currentRecordIndex = -1;
        }
      }
    }
  }

  public void reset() {
    if (records == orignialRecords)
      return;
    records = orignialRecords;
    records.map((r, i) -> r.clearInner());
    selectedRecordsMap = EMPTY_SELECTION;
    deletedRecords = EMPTY_RECORDS;
    this.applyQuickFilter();
    fire("Store.AfterReset", records);
  }

  public void resetCurrentQueryHash(boolean clearCache) {
    if (clearCache) {
      clearCurrentQueryHashCache();
    }
    currentQueryHash = -1;
  }

  void resetCurrentRecordAfterQuery() {
    if (this.size() == 0) {
      this.currentRecordIndex = -1;
      return;
    }
    if (this.size() < this.currentRecordIndex + 1) {
      setCurrentRecordIndex(0);
    }
  }

  protected void resetRunningQueryHash(int queryHash) {
    this.runningQueryHash = -1;
    if (this.isComboCacheEnable()) {
      comboRunningQueryHashPromise.remove(queryHash);
    }
  }

  public Promise<Object> save() {
    return this.saveAll(this.getDirtyRecords().concat(getDeletedRecords()));
  }

  public Promise<Object> saveAll(final List<Record> dirtyRecords) {
    return beforeSaveAll(dirtyRecords).then(o -> saveAllInternal(dirtyRecords, false));
  }

  public Promise<Object> serverValidate(final Record record) {
    List<Record> list = Immutable.List();
    return saveAllInternal(list.push(record), true).then(result -> {
      return Promise.resolve(((List<Record>) result).get(0));
    });
  }

  public abstract Promise<Object> saveAllInternal(List<Record> dirtyRecords, boolean validate);

  public void selectAll() {
    selectAllWithDisableCondition(null, null);
  }

  public void selectAllWithDisableCondition(String disableCondition, StringMap<Object> props) {
    List<Record> recordsChecked = (filteredRecords != null) ? filteredRecords : records;
    selectedRecordsMap = selectedRecordsMap.withMutations(map -> {
      recordsChecked.reduce((m, record, index) -> {
        if (props != null) props.put("rowIndex", index);
        if (disableCondition != null && this.platform.evalBoolean(disableCondition, record, props)) {
          return m;
        }
        m.set(record.uuid, record);
        return m;
      }, map);
    });
    StringMap<Object> p = JsStringMap.create();
    p.put("size", selectedRecordsMap.size);
    fire("Store.RowSelectionChanged", p);
  }

  public void selectRecord(Record r) {
    selectedRecordsMap = selectedRecordsMap.set(r.uuid, r);
    StringMap<Object> p = JsStringMap.create();
    p.put("size", selectedRecordsMap.size);
    fire("Store.RowSelectionChanged", p);
  }

  public Record set(String key, Object value) {
    Record record = this.getCurrentRecord();
    if (record == null) {
      Platform.get().showError("Developer Error", "Missing current record on store " + this.dataSourceAlias + "!");
      return null;
    }
    return this.updateRecord(record, key, value);
  }

  public void setBaseRecordForLOV(Record r) {
    this.baseRecordForLOV = r;
  }

  public Promise<Object> setCurrentRecord(Record r) {
    if (r.store != this) {
      String message = "Invalid record with UUID:" + r.uuid + " of a different store is passed to setCurrentRecord";
      Platform.get().showError("Developer Error!", message);
      DomGlobal.console.error(message);
      DomGlobal.console.error(r);
      return Promise.resolve(false);
    }
    Record record = r.getInner();
    if (record != r) {
      Console.warn("Using an old record to setCurrentRecord", r);
    }

    double index = this.getRecords().indexOf(record);
    // #4064 Here in the setCurrentRecord we are trying to get the index of
    // record as only
    // the inner object and trying to compare it with the local filters full
    // object
    // because of which while getting the index of the objects we are always
    // getting it as -1
    if (index == -1) {
      List<Record> records = this.getRecords();
      double size = records.size;
      for (int i = 0; i < size; i++) {
        Record recordLoop = records.get(i);
        if (recordLoop.getInner() != null && recordLoop.getInner().equals(record)) {
          index = i;
          break;
        }
      }
    }
    if (index != -1) {
      return setCurrentRecordIndex(index);
    }
    String message = "Invalid record with UUID:" + record.uuid + " passed to setCurrentRecord";
    Platform.get().showError("Developer Error!", message);
    DomGlobal.console.error(message);
    DomGlobal.console.error(record);
    return Promise.resolve(false);
  }

  /*
   * will resolve the record at passed index when success else resolve false
   */
  public Promise<Object> setCurrentRecordIndex(final double currentRecordIndex) {
    Record currentRecord = getCurrentRecord();
    return setCurrentRecordIndexWithNewRecord(currentRecordIndex, null, currentRecord);
  }

  private Record setCurrentRecordIndexInternal(double currentRecordIndex) {
    this.currentRecordIndex = currentRecordIndex;
    Record record = this.getRecords().get(this.currentRecordIndex);
    fire("Record.Change", record);
    return record;
  }

  /*
   * will resolve the record at passed index when success else resolve false
   */
  private Promise<Object> setCurrentRecordIndexWithNewRecord(final double toRecordIndex, Record record,
          Record currentRecord) {
    if (this.currentRecordIndex == toRecordIndex && (record == null || record.isEqual(currentRecord))) {
      return Promise.resolve(currentRecord);
    }
    if (toRecordIndex < 0 || toRecordIndex >= this.getRecords().size) {
      Platform.get().showError("Developer Error",
              "Invalid index " + toRecordIndex + " passed to setCurrentRecordIndex. " + this.dataSourceAlias
                      + " store only contains 0 to " + (this.getRecords().size - 1));
      throw new RuntimeException("Invalid currentRecordIndex");
    }

    StringMap<Object> props = JsStringMap.create();
    props.put("fromRecord", currentRecord);
    props.put("toRecord", record != null ? record : this.getRecordAt(toRecordIndex));
    props.put("toRecordIndex", toRecordIndex);
    return fireAndWait("Record.BeforeChange", props).then(result -> {
      if (result) {
        return Promise.resolve(setCurrentRecordIndexInternal(toRecordIndex));
      } else {
        return Promise.reject(new AbortError());
      }
    });
  }

  public void setDataSource(String dataSource) {
    this.dataSource = dataSource;
  }

  public void setDataSourceAlias(String dataSourceAlias) {
    this.dataSourceAlias = dataSourceAlias;
  }

  @JsProperty
  public void setDeleteAllowed(boolean deleteAllowed) {
    if (this.deleteAllowed != deleteAllowed) {
      this.deleteAllowed = deleteAllowed;
      fire("Store.DeleteAllowedChanged", this.deleteAllowed);
    }
  }

  public Record setError(String attr, String message) {
    Record record = this.getCurrentRecord();
    return record.setError(attr, message);
  }

  public void setHeaderFilter(String attribute, StringMap<Object> filterConfig) {
    if (filterConfig == null) {
      headerFilters.remove(attribute);
    } else {
      headerFilters.put(attribute, filterConfig);
    }
  }

  @JsProperty
  public void setInsertAllowed(boolean insertAllowed) {
    if (this.insertAllowed != insertAllowed) {
      this.insertAllowed = insertAllowed;
      if (insertAllowed) {
        makeStoreEditable();
      }
      fire("Store.InsertAllowedChanged", this.insertAllowed);
    }
  }

  public void setOrderBy(String orderBy) {
    this.request.orderBy = orderBy;
  }

  public void setPaged(boolean paged) {
    this.paged = paged;
  }

  public void setPageState(String pageState) {
    this.pageState = pageState;
  }

  public void setParentDataSource(String parentDataSource) {
    this.parentDataSource = parentDataSource;
  }

  public void setPivotGridState(Object pivotGridState) {
    this.pivotGridState = pivotGridState;
  }

  public void setRecords(List<Record> records) {
    this.records = records;
  }

  @JsProperty
  public void setRemoteQuickFilter(String remoteQuickFilter) {
    this.remoteQuickFilter = remoteQuickFilter;
  }

  public void setRequest(RestAPIRequest request) {
    this.request = request;
  }

  public void setSearchFilterConfigs(Array<StringMap<Object>> ioSearchFilterConfigs) {
    this.ioSearchFilterConfigs = ioSearchFilterConfigs;
  }

  public Array<StringMap<Object>> getSearchFilterConfigs() {
    return this.ioSearchFilterConfigs;
  }

  @JsProperty
  public void setUpdateAllowed(boolean updateAllowed) {
    if (this.updateAllowed != updateAllowed) {
      this.updateAllowed = updateAllowed;
      if (updateAllowed) {
        makeStoreEditable();
      }
      fire("Store.UpdateAllowedChanged", this.updateAllowed);
    }
  }

  private void makeStoreEditable() {
    this.plain = false;
    this.getRecords().forEach((r, k) -> {
      r.makeEditable();
      return true;
    });
  }

  public void setUuidAttribute(String uuidAttribute) {
    this.uuidAttribute = uuidAttribute;
  }

  public void setWhereClause(String wc) {
    this.request.whereClause = wc;
  }

  public void setWhereClauseParams(Array<Object> params) {
    this.request.whereClauseParams = params;
  }

  public double size() {
    return raw ? this.data.getLength() : this.getRecords().size;
  }

  public double getTotalLength() {
    return this.totalLength;
  }

  static final String[] COMPARE_FILTER_PROPS = { "comparison", "value" };

  public boolean isSameHeaderFilters(StringMap<StringMap<Object>> headerFiltersJson) {
    if ((headerFiltersJson == null && this.hasHeaderFilters())
            || (headerFiltersJson != null && !this.hasHeaderFilters())) {
      return false;
    }
    boolean same = true;
    if (headerFiltersJson != null) {
      Array<String> keys = headerFiltersJson.keys();
      for (int i = 0; i < keys.getLength(); i++) {
        String key = keys.get(i);
        StringMap<Object> jsonFilter = headerFiltersJson.get(key);
        StringMap<Object> currentFilter = this.getHeaderFilter(key);
        for (String prop : COMPARE_FILTER_PROPS) {
          same = IOCommonUtils.isEqual(currentFilter.get(prop), jsonFilter.get(prop));
          if (!same) {
            break;
          }
        }
      }
    }
    return same;
  }

  public boolean isSameSortState(String column, String order) {
    if (order == null) {
      order = "ASC";
    }
    return IOCommonUtils.isNullEqual(column, this.sortColumn)
            && IOCommonUtils.isNullEqual(order, this.sortOrder == null ? "ASC" : this.sortOrder);
  }

  public Promise<Object> sort(String column, String order) {
    if (order == null) {
      order = "ASC";
    }
    if (isSameSortState(column, order)) {
      return Promise.resolve(false);
    }
    String oldSortColumn = this.sortColumn;
    String oldSortOrder = this.sortOrder;
    String oldOrderBy = this.request.orderBy;

    if (column == null) {
      sortColumn = null;
      sortOrder = null;
      this.request.orderBy = null;
    } else {
      sortColumn = column;
      sortOrder = order;
      this.request.orderBy = "#" + column + "# " + order;
    }

    return this.isQueryAllowed(this.request, false).then(result -> {
      if (result) {
        this.forceClear(true);
        this.request.offset = 0;
        return queryContinue(this.request, false, true, null);
      } else {
        sortColumn = oldSortColumn;
        sortOrder = oldSortOrder;
        this.request.orderBy = oldOrderBy;
        return Promise.resolve(false);
      }
    });
  }

  public void setSortState(String column, String order) {
    if (order == null) {
      order = "ASC";
    }

    if (column != null) {
      sortColumn = column;
      sortOrder = order;
      this.request.orderBy = "#" + column + "# " + order;
    }
  }

  @JsIgnore
  public Promise<Object> sortLocally(String column, String order, String itemType) {
    return sortLocally(column, order, itemType, false);
  }

  public Promise<Object> sortLocally(String column, String order, String itemType, boolean forceSort) {
    if (order == null) {
      order = "ASC";
    }
    if (!forceSort && isSameSortState(column, order)) {
      return Promise.resolve(false);
    }

    if (column == null) {
      sortColumn = null;
      sortOrder = null;
    } else {
      sortColumn = column;
      sortOrder = order;
    }

    if (this.records != null) {
      List<Record> sortLocalRecords = Util.sortLocalRecords(this.records, column, order, itemType);
      this.forceClear(false);
      this.records = sortLocalRecords;
      return Promise.resolve(this.records);
    } else {
      return Promise.resolve(false);
    }
  }

  /*
   * This is also called from Transaction.js
   */
  public void startSaveAll(boolean validate) {
    busy = true;
    String maskPageOnPost = this.md.get("maskPageOnPost");
    String silentPost = this.md.get("silentPost");
    if ("Y".equals(maskPageOnPost)) {
      Platform.increaseMaskCounter();
    }
    boolean silentServerValidate = "Y".equals(this.md.get("silentServerValidate"));
    boolean silent = (silentServerValidate && validate) || "Y".equals(silentPost);
    if (silent) {
      Platform.increaseSilentPostBusyCounter();
      Platform.get().fire("PreSave", JsPlainObj.$jsPlainObj("silentPostStoreCount", Platform.silentPostBusyCounter(), "message",
              validate ? (silentServerValidate ? "Validating..." : "Validating... Please wait...")
                      : "Posting changes...",
              "maskPage", Platform.maskCounter(), "silent", silent));
    } else {
      Platform.increaseBusyCounter();
      Platform.get().fire("PreSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message",
              validate ? (silentServerValidate ? "Validating..." : "Validating... Please wait...")
                      : "Posting changes...",
              "maskPage", Platform.maskCounter(), "silent", silent));
    }
  }

  public void afterSaveAll() {
    busy = false;
  }

  public void subscribeToHeaderFilter(String attribute, EventHandler<StringMap<Object>> listener) {
    headerFilters.subscribe(attribute, listener);
  }

  private void unbind() {
    if (dependsOnStores != null) {
      for (AbstractDataStore store : dependsOnStores) {
        store.removeListeners(this::handleDependStoreChange, "Record.Update", "Record.Delete", "Record.Change",
                "Store.AfterQuery", "Store.AfterClear", "Store.AfterCreate", "Store.AfterSave", "Store.Filter",
                "Store.AfterReset");
      }
      dependsOnStores.clear();
      dependsOnStores = null;
    }
  }

  public void unregisterProxy() {
    // At a time, we can have only one proxy for chart and grid. So directly
    // setting it null.
    this.proxy = null;
  }

  public void unsubscribeToHeaderFilter(String attribute, EventHandler<StringMap<Object>> listener) {
    headerFilters.unsubscribe(attribute, listener);
  }

  public void updateDataRecordAtIndex(double index, Record r) {
    updateRecordAtIndexInternal(index, r);
    fire("Record.DataUpdate", r);
  }

  public Record updateRecord(Record r, String key, Object value) {
    Record newRecord = null;
    if (r == null) {
      Platform.get().showError("Developer Error", "Missing current record on store " + this.dataSourceAlias + "!");
      return null;
    }
    if (!updateAllowed && r.isFromDB()) {
      Platform.get().showError("Setup Issue", "You are not allowed to update a record");
      return null;
    }
    try {
      Record record = r.getInner();
      if (record != r) {
        Console.warn("Using an old record to update " + key + " with ", value, " in " + this.dataSourceAlias);
      }
      newRecord = record.set(key, value);
    } catch (Throwable e) {
      Platform.get().handleException(e);
    }
    return newRecord;
  }

  public void updateRecordAtIndex(double index, Record r) {
    updateRecordAtIndexInternal(index, r);
    fire("Record.Update", r);
  }

  private void updateRecordAtIndexInternal(double index, Record r) {
    if (index < 0) {
      this.platform.showError("Developer Error", "Invalid record index " + index + " passed to update record!");
    }
    if (filteredRecords != null) {
      if (index >= filteredRecords.size) {
        this.platform.showError("Developer Error", "Invalid record index " + index + " passed to update record!");
      }
      Record origRecord = filteredRecords.get(index);
      filteredRecords = filteredRecords.set(index, r);
      records = records.set(records.indexOf(origRecord), r);
    } else {
      if (index >= records.size) {
        this.platform.showError("Developer Error", "Invalid record index " + index + " passed to update record!");
      }
      records = records.set(index, r);
    }
    resetCurrentQueryHash(true);
  }

  private void updateWhereClauseParams(String event, String wc, Array<Object> params, Object source) {
    if (this.raw && !IOCommonUtils.isParamsArrayEqual(this.request.whereClauseParams, params)) {
      this.data = EMPTY_DATA;
      this.request.whereClauseParams = params;
      this.request.whereClause = wc;
      StringMap<Object> props = JsStringMap.create();
      props.put("event", event);
      props.put("source", source);
      fire("Store.OnWhereClauseParamsChange", props);
    }
  }

  /* This is used in the test case. */
  public void commit() {
    Array<Record> array = JsArray.create();
    deletedRecords = EMPTY_RECORDS;
    records = records.withMutations(mutableRecords -> {
      this.getDirtyRecords().forEach((record, index) -> {
        if (record.isDelete()) {
          return true;
        }
        Record savedRecord = record.commit(Immutable.Map(data.get((int) index)));
        array.push(savedRecord);
        double rindex = records.indexOf(record);
        if (rindex != -1) {
          mutableRecords.set(rindex, savedRecord);
        } else {
          // this record that is being save is not part of the store...
          // could be programmatic store
        }
        return true;
      });
    });
    orignialRecords = records;
  }

  public PlatformContext getPlatformContext() {
    return this.platform;
  }

  public boolean isSameCurrentFilter(String currentFilter) {
    if ((currentFilter == null || currentFilter.isEmpty()) &&
            (this.currentFilter == null || this.currentFilter.isEmpty())) {
      return true;
    }
    if (currentFilter != null) {
      return currentFilter.equals(this.currentFilter);
    }
    if (this.currentFilter != null) {
      return this.currentFilter.equals(currentFilter);
    }
    return false;
  }

  public boolean isSameRemoteQuickFilter(String remoteQuickFilter) {
    if ((remoteQuickFilter == null || remoteQuickFilter.isEmpty())
            && (this.remoteQuickFilter == null || this.remoteQuickFilter.isEmpty())) {
      return true;
    }
    if (remoteQuickFilter != null) {
      return remoteQuickFilter.equals(this.remoteQuickFilter);
    }
    if (this.remoteQuickFilter != null) {
      return this.remoteQuickFilter.equals(remoteQuickFilter);
    }
    return false;
  }

}
