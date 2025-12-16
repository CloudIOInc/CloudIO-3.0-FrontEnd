
package io.cloudio.client.context;

import static io.cloudio.client.metadata.records.MetaProps.itemId;
import static io.cloudio.client.metadata.records.MetaProps.itemType;
import static io.cloudio.client.metadata.records.MetaProps.visible;
import static io.cloudio.client.metadata.records.MetaProps.visibleCondition;

import java.util.HashMap;
import java.util.HashSet;

import com.google.gwt.user.client.Window;

import elemental2.core.JsObject;
import elemental2.dom.DomGlobal;
import elemental2.dom.RequestInit;
import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import gwt.interop.utils.client.JSON;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import gwt.react.client.elements.ReactElement;
import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.components.ComponentRenderer;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.AbstractJSONStore;
import io.cloudio.client.data.InternetService;
import io.cloudio.client.data.Record;
import io.cloudio.client.data.RestAPIRequest;
import io.cloudio.client.data.Util;
import io.cloudio.client.expression.ExpressionContext;
import io.cloudio.client.expression.ExpressionEngine;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.immutablejs.FilterCallback;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.MetadataStore;
import io.cloudio.client.immutablejs.StoreHelper;
import io.cloudio.client.immutablejs.WithMutationsCallback;
import io.cloudio.client.metadata.HotKeyEventHandler;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.JsAnimationCallback;
import io.cloudio.client.metadata.JsAnimationHandle;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.metadata.UpdatePropFunction;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.AbortError;
import io.cloudio.client.utils.IOCommonUtils;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

@JsType(namespace = "iocontext")
public class PlatformContext extends Platform {
  private static final String PAGE_ACCESS_MSG = "Page cannot be saved as it belongs to a different org. It's only for viewing purpose.";
  private static final String CANNOT_SAVE = "Cannot save";
  private static final String CHANGE_MSG = "Looks like you have unsaved changes in the page/controller and other developer has made some changes.\n"
          + "Do you want to refresh the Page & Controller?";
  private static final String CONTROLLER_MSG = "Looks like you have unsaved changes in the controller and other developer has commited the changes to the same controller.\n"
          + "Do you want to refresh the controller?";
  private static List<Map<Object>> EMPTY_LIST = Immutable.List();
  private static StringMap<Object> EMPTY_STRING_MAP = JsStringMap.create();
  private boolean allowUpdatePageOnRefresh = true;
  private JsAnimationHandle animationHandle;
  boolean changed = false;
  boolean currentUserisActiveUser = false;
  private IOContext io;
  private Callback lovPopup;
  private Callback wfPopup;
  private Callback multiLOVPopup;
  private IsWaiting lovPopupIsWaiting;
  private IsWaiting multiLovPopupIsWaiting;
  private HashMap<String, Object> pageCache = new HashMap<>();
  public Platform parent;
  private BaseProps props;
  @JsIgnore
  AbstractJSONStore raUserAudit;
  private Double refreshTimeout = 0d;
  private Map<Object> state = Immutable.Map();
  private boolean userPromptedForPageOnRefresh = false;
  private String windowsScrollerItemId;
  public double devModeToggleCount = 0;
  private static HashMap<String, HotKeyEventHandler<Object>> hotkeysListener = new HashMap<>();

  public PlatformContext(IOContext io, BaseProps rootProps, Platform parent) {
    this.io = io;
    this.props = rootProps;
    this.props.platform = this;
    this.parent = parent;
  }

  public void actionCallback(String action, boolean undoable, Map<Object> md, Object[] params) {
    if (md == null) {
      return;
    }
    if (action.startsWith("context.")) {
      throw new RuntimeException("Invalid action " + action);
    } else {
      MetadataStore oldStore = props.mdHelper.getStore();
      props.mdHelper.use(props.mdHelper.getStore().onAction(action, md, params, this));
      props.md = props.mdHelper.rootMetaData();
      if (oldStore == props.mdHelper.getStore()) {
        return;
      }
    }
    fireStoreChangedEvent(undoable);
  }

  public void addItems(Array<Map<Object>> mds, Object[] params, boolean undoable) {
    MetadataStore oldStore = props.mdHelper.getStore();
    props.mdHelper.use(props.mdHelper.getStore().addItems(mds, params, this));
    props.md = props.mdHelper.rootMetaData();
    if (oldStore == props.mdHelper.getStore()) {
      return;
    }

    fireStoreChangedEvent(undoable);
  }

  public void addToLOVQueue(Object lovRequest) {
    if (lovPopup != null) lovPopup.execute(lovRequest);
  }

  public void showWFNotes(Object wfParams) {
    if (wfPopup != null) wfPopup.execute(wfParams);
  }

  public void addToMultiLOVQueue(Object lovRequest) {
    if (multiLOVPopup != null) multiLOVPopup.execute(lovRequest);
  }

  public void backupMetadata() {
    props.mdHelper.backup();
  }

  @Override
  public Boolean canRedo() {
    return props.mdHelper != null && props.mdHelper.getUndoRedoHistory().canRedo();
  }

  @Override
  public Boolean canUndo() {
    return props.mdHelper != null && props.mdHelper.getUndoRedoHistory().canUndo();
  }

  private void checkAndSetUndoRedoState() {
    dataBus.put("canUndo", props.mdHelper.getUndoRedoHistory().canUndo());
    dataBus.put("canRedo", props.mdHelper.getUndoRedoHistory().canRedo());
  }

  public void clearMetadataBackup() {
    props.mdHelper.clearBackup();
  }

  public final Map<Object> createMap(JsPlainObj json) {
    return MetadataStore.fromSubJson(json, this);
  }

  public void doPaste(JsPlainObj json, String target, String beforeAfter, String child) {
    this.doPasteInternal(json, target, beforeAfter, child, true);
  }

  public void doPasteInternal(JsPlainObj json, String target, String beforeAfter, String child, boolean undoable) {
    props.mdHelper.use(props.mdHelper.getStore().doPaste(json, target, beforeAfter, child, this));
    props.md = props.mdHelper.rootMetaData();
    fireStoreChangedEvent(undoable);
  }

  public Map<Object> deleteChildren(String itemID) {
    return this.deleteChildren(item(itemID));
  }

  private Map<Object> deleteChildren(final Map<Object> md) {
    try {
      MetadataStore oldStore = props.mdHelper.getStore();
      props.mdHelper.use(MetadataStore.deleteChildren(props.mdHelper.getStore(), md, this));
      props.md = props.mdHelper.rootMetaData();
      if (oldStore != props.mdHelper.getStore()) {
        fireStoreChangedEvent(false);
      }
      Map<Object> newMd = item(itemId(md));
      dataBus.put("$mdUpdated", newMd);
      return newMd;
    } catch (Throwable t) {
      handleException(t);
    }
    return null;
  }

  public final void ensureRouteVisible(String pageId, String route) {
    String itemId = (String) this.getMetadataIn(JsArray.create("routeMap", route));
    if (itemId != null) {
      this.actionCallback("goTo", false, item(itemId), new Object[] { itemId });
    }
  }

  public final ExpressionOutput getExpressionOutput(String ex, Record record, StringMap<Object> props) {
    ExpressionContext context = new ExpressionContext(this, record, props);
    ExpressionOutput eo = new ExpressionOutput();
    try {
      Object val = evalWithContext(ex, context);
      if (val == null) {
        eo.outputType = "NULL";
        eo.outputValue = "NULL";
      } else if (val instanceof String) {
        eo.outputValue = (String) val;
        eo.outputType = "String";
      } else if (val instanceof Number) {
        eo.outputType = "Number";
        eo.outputValue = val.toString();
      } else if (val instanceof Boolean) {
        eo.outputType = "Boolean";
        eo.outputValue = Boolean.toString((Boolean) val);
      } else {
        eo.outputType = "Object";
        eo.outputValue = val.toString();
        eo.outputObject = val;
      }
    } catch (Throwable t) {
      eo.outputType = "Error";
      eo.errorMessage = t.getMessage();
    }
    return eo;
  }

  public final Object eval(String ex, Record record, StringMap<Object> props) {
    if (ex == null || ex.trim().length() == 0) return null;
    ExpressionContext context = new ExpressionContext(this, record, props);
    return evalWithContextAndExceptionHandling(ex, context);
  }

  @JsIgnore
  public final Object evalWithContext(String ex, IContext context) {
    if (ex == null || ex.trim().length() == 0) return null;
    Object value = ExpressionEngine.eval(ex, context);
    if (value instanceof io.cloudio.client.future.Promise) {
      Promise p = new Promise(new Promise.PromiseExecutorCallbackFn<Object>() {
        @Override
        public void onInvoke(ResolveCallbackFn<Object> resolve, RejectCallbackFn reject) {
          io.cloudio.client.future.Promise promise = (io.cloudio.client.future.Promise) value;
          promise.done(new io.cloudio.client.future.Function() {
            @Override
            public void f(Object result) {
              resolve.onInvoke(result);
            }
          }).fail(new io.cloudio.client.future.Function() {
            @Override
            public void f(Throwable e) {
              reject.onInvoke(e);
            }
          });
        }
      });
      return p;
    } else {
      return value;
    }
  }

  @JsIgnore
  public final Object evalWithContextAndExceptionHandling(String ex, IContext context) {
    try {
      return evalWithContext(ex, context);
    } catch (Throwable t) {
      handleException(t);
      return null;
    }
  }

  public final Boolean evalBoolean(String ex, Record record, StringMap<Object> props) {
    Object result = eval(ex, record, props);
    if (result == null)
      return false;
    if (result instanceof Boolean) {
      return (Boolean) result;
    }
    if (result instanceof Number) {
      return ((Number) result).intValue() != 0;
    }
    if (result instanceof String) {
      return !"N".equals(result);
    }
    if (result instanceof Promise) {
      this.showError("Developer Error", "Expression " + ex + " must not return a Promise. Expected a boolean result");
    }
    return true;
  }

  public final Object evalString(String ex, Record record, StringMap<Object> props) {
    Object result = eval(ex, record, props);
    if (result == null) {
      return null;
    }
    if (result instanceof String)
      return result;
    if (result instanceof Promise) {
      return result;
    }
    return result.toString();
  }

  public final String evalStringProperty(String property, StringMap<Object> props) {
    Map<Object> md = (Map<Object>) props.get("md");
    Record record = (Record) props.get("record");
    String exp = (String) md.get(property);
    if (isExpression(exp)) {
      return evalStringOnly(exp, record, props);
    }
    return exp;
  }

  public final String evalStringOnly(String ex, Record record, StringMap<Object> props) {
    Object result = eval(ex, record, props);
    if (result == null) {
      return null;
    }
    if (result instanceof String)
      return (String) result;
    if (result instanceof Promise) {
      return "Promise!";
    }
    return result.toString();
  }

  public final Double evalDoubleOnly(String ex, Record record, StringMap<Object> props) {
    Object result = eval(ex, record, props);
    if (result == null) {
      return null;
    }
    if (result instanceof Number)
      return ((Number) result).doubleValue();
    if (result instanceof String) {
      try {
        return Double.parseDouble((String) result);
      } catch (Exception e) {
        return null;
      }
    }
    return null;
  }

  public Array<String> extractAliasesFromExpression(String expression, String defaultDataSourceAlias) {
    return Util.extractAliasesFromExpression(expression, defaultDataSourceAlias, this);
  }

  public final Map<Object> findParent(String childItemId, FilterCallback<Map<Object>> filterFn) {
    return MetadataStore.findParent(props.mdHelper.getStore(), childItemId, filterFn);
  }

  public final Map<Object> findParentOfType(String childItemId, String parentType) {
    return props.mdHelper.findParentOfType(childItemId, parentType);
  }

  public void fireStoreChangedEvent(final boolean undoable) {
    if (animationHandle != null) {
      animationHandle.cancel();
    }
    if (undoable) {
      fireStoreChangedEventDeffered(undoable);
    } else {
      animationHandle = this.requestAnimationFrame(new JsAnimationCallback() {
        @Override
        public void execute(double timestamp) {
          animationHandle = null;
          fireStoreChangedEventDeffered(undoable);
        }
      }, null);
    }
  }

  public void fireStoreChangedEventDeffered(final boolean undoable) {
    if (undoable) {
      props.mdHelper.getUndoRedoHistory().add(props.mdHelper.getStore());
    }
    checkAndSetUndoRedoState();
    if (!eventsDisabled) {
      // Console.log("State Changed...");
      fire(PAGE_STATE_CHANGED + "-" + io.pageId, props);
    }
  }

  public Object getData(String key) {
    return pageCache.get(key);
  }

  public AbstractDataStore getDataStore(String dataSource, String dataSourceAlias) {
    return AbstractDataStore.getDataStoreFromCache(dataSource, dataSourceAlias, getPageState());
  }

  public final String getItemDataSource(String itemId) {
    return getMDHelper().getStore().getItemDataSource(itemId);
  }

  public List<Map<Object>> getItemVisibleChildren(final Map<Object> md, final Record r) {
    return getVisibleChildrenInternal(md.get("children"), r, true);
  }

  public StoreHelper getMDHelper() {
    return props.mdHelper;
  }

  public Map<Object> getMetadataById(String itemId) {
    return props.mdHelper.item(itemId);
  }

  public Object getMetadataIn(Array path) {
    return props.mdHelper.getStore().getWithPath(path);
  }

  public MetadataStore getMetadataStore() {
    return props.mdHelper.getStore();
  }

  public String getPageCode() {
    return (String) pageRecords.get(pageId()).get("pageCode");
  }

  public String getPageController() {
    return (String) this.getMetadataIn(JsArray.create("_page", "controller"));
  }

  @Override
  public boolean isReportPage() {
    Object pageType = this.getMetadataIn(JsArray.create("_page", "pageType"));
    return pageType != null && "REACT_REPORT".equals(pageType);
  }

  @Override
  public boolean isPublished() {
    Object published = this.getMetadataIn(JsArray.create("_page", "published"));
    return isReportPage() && published != null && "Y".equals(published);
  }

  public String getPageControllerName() {
    return (String) this.getMetadataIn(JsArray.create("_page", "controllerName"));
  }

  public Map<Object> getPageItemData() {
    return props.mdHelper != null ? props.mdHelper.pageData() : null;
  }

  public String getPageItemId() {
    return props.mdHelper != null ? props.mdHelper.pageData().get("itemId") : null;
  }

  public String getPageName() {
    return (String) pageRecords.get(pageId()).get("pageName");
  }

  @Override
  public String getPageState() {
    return this.pageState();
  }

  public Map<Object> getParentItemData(String itemId) {
    return props.mdHelper.getParentItemData(itemId);
  }

  public String getParentItemId(String itemId) {
    return props.mdHelper.getParentItemId(itemId);
  }

  @JsProperty(name = "props")
  public BaseProps getProps() {
    return this.props;
  }

  @JsProperty(name = "roleCode")
  public String getRoleCode() {
    return getSession().getRoleCode();
  }

  public Object getRootProp(String prop) {
    return props.getObj(prop);
  }

  @JsProperty(name = "sessionId")
  public String getSessionId() {
    return getSession().getSessionId();
  }

  public StringMap<Object> getState(Map<Object> md) {
    StringMap<Object> itemState = state.get(itemId(md));
    if (itemState == null) {
      itemState = EMPTY_STRING_MAP;
    }
    return itemState;
  }

  public AbstractDataStore getStoreForItemData(Map<Object> md) {
    return AbstractDataStore.getStoreForItemData(md, false, pageState(), null, this);
  }

  public List getTransactionDataSources(String transactionCode) {
    return IOReactAPI.getIO().getTransactionDataSources(this, transactionCode);
  }

  public List<Map<Object>> getVisibleChildren(final BaseProps p) {
    return getVisibleChildrenInternal(p.mdchildren, p.record, false);
  }

  @JsIgnore
  private List<Map<Object>> getVisibleChildrenInternal(final List<Map<Object>> mdchildren, Record record,
          boolean eval) {
    if (mdchildren == null || mdchildren.size == 0) {
      return EMPTY_LIST;
    }
    return mdchildren.filter((c, i) -> isItemVisible(c, record, eval));
  }

  public String getWindowsScrollerItemId() {
    return windowsScrollerItemId;
  }

  public final void goToFirstField(String parentItemId, Double row) {
    MetadataStore oldStore = this.getMetadataStore();
    PlatformContext context = this;
    MetadataStore newStore = oldStore.withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        MetadataStore.goToFirstFieldWithMutation(collection, parentItemId, row, context);
      }
    });
    props.mdHelper.use(newStore);
    props.md = props.mdHelper.rootMetaData();
    if (oldStore != props.mdHelper.getStore()) {
      fireStoreChangedEvent(false);
    }

  }

  public final void goToTargetItem(String itemId, Double row) {

    MetadataStore oldStore = this.getMetadataStore();
    MetadataStore newStore = oldStore.withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        MetadataStore.goToWithMutation(collection, itemId);
      }
    });

    if (row != null) {
      Map<Object> parentDs = newStore.getDataSourceParent(itemId);
      if (parentDs != null) {
        AbstractDataStore store = getStoreForItemData(parentDs);
        if (store != null && store.size() > row.doubleValue()) {
          store.setCurrentRecordIndex(row.doubleValue());
        }
      }
    }

    props.mdHelper.use(newStore);
    props.md = props.mdHelper.rootMetaData();
    if (oldStore != props.mdHelper.getStore()) {
      fireStoreChangedEvent(false);
    }

  }

  public boolean hasDeveloperChangedTheController() {
    return !pageRecords.get(pageId()).get("controller").equals(getPageController());
  }

  @Override
  @JsProperty(name = "ioType")
  public String ioType() {
    return "PlatformContext";
  }

  @Override
  public boolean isDeveloperMode() {
    return "Y".equals(getProfileValue("DEVELOPER_MODE"));
  }

  @Override
  public boolean isReportDeveloper() {
    Object createdBy = this.getMetadataIn(JsArray.create("_page", "createdBy"));
    Object userId = this.getSession().getValue("userId");
    return isReportPage() && hasRole("REPORTING_WORKCENTER") && userId != null && createdBy != null
            && userId == createdBy;
  }

  public boolean isExtensionPage() {
    return "Y".equals(getPageItemData().get("extensionPage"));
  }

  public boolean isItemDirty(String itemId) {
    return this.getMDHelper().isItemDirty(itemId);
  }

  public boolean isItemVisible(Map<Object> c, final Record record, boolean eval) {
    String itemType = itemType(c);
    if (itemType == null || "io.Popover".equals(itemType) || "io.Pulse".equals(itemType)
            || itemType.startsWith("io.Trigger")) {
      return false;
    }
    return isItemVisibleInternal(c, record, eval);
  }

  public boolean isItemVisibleInternal(Map<Object> c, final Record record, boolean eval) {
    if (!visible(c) && !(Platform.get().isDeveloperMode() && IOReactAPI.getIO().isShowHiddenComponents())) {
      return false;
    }
    if (IOReactAPI.getIO().isExtraLargeScreen() && "Y".equals(c.get("xlHide"))) {
      return false;
    } else if (IOReactAPI.getIO().isLargeScreen() && "Y".equals(c.get("lgHide"))) {
      return false;
    } else if (IOReactAPI.getIO().isMediumScreen() && "Y".equals(c.get("mdHide"))) {
      return false;
    } else if ((IOReactAPI.getIO().isSmallScreen() || IOReactAPI.getIO().isExtraSmallScreen())
            && "Y".equals(c.get("smHide"))) {
      return false;
    }

    if (Platform.get().isDeveloperMode() && IOReactAPI.getIO().isShowHiddenComponents()) {
      return true;
    }

    if (!eval)
      return true;

    String visibleCondition = visibleCondition(c);
    if (visibleCondition == null || visibleCondition.isEmpty()) {
      return true;
    }
    return this.evalBoolean(visibleCondition, record, null);
  }

  public boolean isLOVWaiting(Map<Object> md, Record record) {
    if (lovPopupIsWaiting != null) {
      return lovPopupIsWaiting.execute(md, record);
    } else {
      return false;
    }
  }

  public boolean isMultiSelectLOVWaiting(Map<Object> md, Record record) {
    if (multiLovPopupIsWaiting != null) {
      return multiLovPopupIsWaiting.execute(md, record);
    } else {
      return false;
    }
  }

  @Override
  public boolean isOrgPage() {
    return IOCommonUtils.isEqual(io.page.record().get("orgId"), Session.get().getValue("orgId"));
  }

  public final boolean isParentChild(String parent, String child) {
    return props.mdHelper.isParentChild(parent, child);
  }

  public Boolean isTransactionBusy(String transactionCode) {
    return IOReactAPI.getIO().isTransactionBusy(transactionCode, this);
  }

  public Boolean isTransactionDirty(String transactionCode) {
    return IOReactAPI.getIO().isTransactionDirty(this, transactionCode);
  }

  public boolean isTriggerOrActionVisible(Map<Object> c, final Record record) {
    return isItemVisibleInternal(c, record, true);
  }

  public boolean isVisible(final Map<Object> c) {
    if (!visible(c)) {
      return false;
    }
    String visibleCondition = visibleCondition(c);
    if (visibleCondition == null || visibleCondition.isEmpty()) {
      return true;
    }
    return this.evalBoolean(visibleCondition, this.emptyRecord(), null);
  }

  public Map<Object> item(String itemId) {
    return props.mdHelper == null ? null : props.mdHelper.item(itemId);
  }

  public final void makeCurrent() {
    this.setCurrentPageId(io.pageId);
  }

  public final Map<Object> mergeMetadata(Map<Object> md, boolean undoable, JsPlainObj value) {
    return mergeMetadataById(itemId(md), undoable, value);
  }

  public final Map<Object> mergeMetadataById(String itemId, boolean undoable, JsPlainObj value) {
    try {
      // Console.clear();
      // Console.log("xxx mergeMetadataById " + itemId);
      // Console.log(value);
      MetadataStore oldStore = props.mdHelper.getStore();
      MetadataStore newStore = MetadataStore.mergeMetadata(props.mdHelper.getStore(), itemId, value);
      if (oldStore == newStore) {
        // Console.log("xxx no changes...");
      } else {
        props.mdHelper.use(newStore);
        props.md = props.mdHelper.rootMetaData();
        if (itemId.equals(dataBus.get("$selectedItemInDesigner"))) {
          if (value.getStr("itemId") != null) {
            itemId = value.getStr("itemId");
            selectItemInDesigner(itemId);
          }
        }
        fireStoreChangedEvent(undoable);
      }
    } catch (Throwable t) {
      handleException(t);
    }
    Map<Object> newMd = item(itemId);
    dataBus.put("$mdUpdated", newMd);
    return newMd;
  }

  @JsProperty(name = "pageId")
  public String pageId() {
    return io.pageId;
  }

  public String getActualPageId() {
    if (io.pageId == null) {
      return null;
    }
    String _pid = io.pageId;
    // #1315 Page can be an extension page, in that case value before dot
    // will be the actual page uid, value after dot will be extension rule uid
    if (_pid.indexOf(".") > 0) {
      _pid = _pid.substring(0, _pid.indexOf("."));
    }
    return _pid;
  }

  @JsProperty(name = "pageState")
  public String pageState() {
    return io.pageState;
  }

  public String parseWhereClause(String where, Array<Object> params, AbstractDataStore source, Record record)
          throws Exception {
    return Util.parseWhereClause(where, params, source, this, record);
  }

  public void redo() {
    if (this.canRedo()) {
      props.mdHelper.use(props.mdHelper.getUndoRedoHistory().redo());
      props.md = props.mdHelper.rootMetaData();
      fireStoreChangedEvent(false);
      String previousItemId = (String) getMetadataIn(JsArray.create("data", "selectedItemId"));
      if (previousItemId == null) {
        previousItemId = (String) dataBus.get("$selectedItemInDesigner");
        if (item(previousItemId) == null) {
          previousItemId = null;
        }
      }
      selectItemInDesigner(previousItemId, true);
    }
  }

  public void removePage(String pageId, String pageState) {
    pageRecords.remove(pageId);
    removeContext(pageState);
  }

  public void refreshPage() {
    AbstractJSONStore store = getJSONStore("$IOPagesMD");
    RestAPIRequest request = RestAPIRequest.create();
    request.data = JsPlainObj.$jsPlainObj("pageId", pageId());
    request.limit = 1;

    store.query(request, true).then(result -> {
      Array<StringMap<Object>> data = (Array<StringMap<Object>>) result;
      StringMap<Object> newPage = data.get(0);
      StringMap<Object> oldPage = pageRecords.get(pageId());
      if (!newPage.get("versionId").equals(oldPage.get("versionId"))) {

        boolean controllerChanged = !newPage.get("controller").equals(oldPage.get("controller"));
        boolean templateChanged = !newPage.get("templateHtml").equals(oldPage.get("templateHtml"));
        if ((controllerChanged || templateChanged)) {
          // || Window.confirm(CONFIRMATION_MSG)
          if (canUndo() && !userPromptedForPageOnRefresh) {
            String msg;
            if (controllerChanged && !templateChanged && hasDeveloperChangedTheController()) {
              msg = CONTROLLER_MSG;
            } else {
              msg = CHANGE_MSG;
            }
            allowUpdatePageOnRefresh = Window.confirm(msg);
            userPromptedForPageOnRefresh = true;
          }
          if (refreshTimeout > 0) {
            DomGlobal.clearTimeout(refreshTimeout);
            refreshTimeout = 0d;
          }
          refreshTimeout = DomGlobal.setTimeout(p -> {
            refreshTimeout = 0d;
            if (allowUpdatePageOnRefresh) {
              pageRecords.put(pageId(), newPage);
              if (controllerChanged && !templateChanged) {
                // Only update the page
                updateMetadataIn(JsArray.create("_page"), newPage, false);
                dataBus.put("$controllerUpdated", newPage);
                this.backupMetadata();
              } else {
                JsPlainObj json = JSON.parse((String) newPage.get("templateHtml"));
                props.mdHelper.use(MetadataStore.fromJson(json, newPage, this));
                this.backupMetadata();
                props.md = props.mdHelper.rootMetaData();
                fireStoreChangedEvent(false);
              }
            }
            userPromptedForPageOnRefresh = false;
          }, 500d);
        }
      }
      return Promise.resolve(data);
    });
  }

  public void registerLOVHandler(Callback c) {
    this.lovPopup = c;
  }

  public void registerWFNotesHandler(Callback c) {
    this.wfPopup = c;
  }

  public void registerLOVHandlerIsWaiting(IsWaiting c) {
    this.lovPopupIsWaiting = c;
  }

  public void registerMultiLOVHandler(Callback c) {
    this.multiLOVPopup = c;
  }

  public void registerMultiLOVHandlerIsWaiting(IsWaiting c) {
    this.multiLovPopupIsWaiting = c;
  }

  public ReactElement<?, ?> render(Map<Object> md, Record record, BaseProps p, UpdatePropFunction updatePropFunction) {
    return ComponentRenderer.render(md, record, p, updatePropFunction);
  }

  public Array<ReactElement<?, ?>> renderChildren(final BaseProps p, UpdatePropFunction updatePropFunction) {
    return renderGivenChildren(p.mdchildren, p, updatePropFunction);
  }

  public Array<ReactElement<?, ?>> renderGivenChildren(List<Map<Object>> mdchildren, final BaseProps p,
          UpdatePropFunction updatePropFunction) {
    List<Map<Object>> visibleChildren = getVisibleChildrenInternal(mdchildren, p.record, false);
    if (visibleChildren == null || visibleChildren.size == 0) {
      return null;
    }
    p.remove("autoSizerStyle");
    return visibleChildren.map((child, key) -> ComponentRenderer.render(child, null, p, updatePropFunction)).toArray();
  }

  public final void restoreMetadata() {
    props.mdHelper.restore();
    props.md = props.mdHelper.rootMetaData();
    fireStoreChangedEvent(false);
  }

  public final void restoreMetadataStore(MetadataStore store) {
    if (store != null) {
      props.mdHelper.use(store);
      props.md = props.mdHelper.rootMetaData();
      fireStoreChangedEvent(false);
    } else {
      this.showError("Developer Error!", "restoreMetadataStore called with null store!");
    }
  }

  public Promise<Object> saveMetaData() {
    if (isOrgPage()) {
      String pageId = props.mdHelper.getPageId();
      AbstractJSONStore jsonStore = getJSONStore("$IOPagesMD");
      StringMap<Object> record = pageRecords.get(pageId);
      record.put("templateHtml", JSON.stringify(props.md.toJS(), (key, value) -> {
        if ((key.length() > 0 && key.charAt(0) == '$') || value == null || "".equals(value)
                || ("children".equals(key) && ((Array) value).getLength() == 0)) {
          return IOReactAPI.getIO().undefined();
        }
        return value;
      }, 2));
      record.put("controller", this.getMetadataIn(JsArray.create("_page", "controller")));
      return jsonStore.saveRow(record).then(result -> {
        pageRecords.put(pageId, result);
        props.mdHelper.save();
        checkAndSetUndoRedoState();
        trackUserOnChange(false);
        selectItemInDesigner((String) getMetadataIn(JsArray.create("data", "selectedItemId")), true);
        return Promise.resolve(result);
      });
    } else {
      showError(CANNOT_SAVE, PAGE_ACCESS_MSG);
      return Promise.reject(new AbortError());
    }
  }

  public Promise<Object> publishReport() {
    if (!isOrgPage()) {
      showError(CANNOT_SAVE, PAGE_ACCESS_MSG);
      return Promise.reject(new AbortError());
    }
    String pageId = props.mdHelper.getPageId();
    StringMap<Object> record = pageRecords.get(pageId);
    record.put("published", "Y");
    return saveMetaData();
  }

  public Promise<Object> saveTransaction(String transactionCode) {
    return IOReactAPI.getIO().saveTransaction(this, transactionCode);
  }

  @JsIgnore
  public void selectItemInDesigner(String itemId) {
    selectItemInDesigner(itemId, false);
  }

  public final void selectItemInDesigner(String itemId, boolean force) {
    if (dataBus.get("$props.lockedItemId") != null) {
      return;
    }
    if (itemId == null || !itemId.equals(dataBus.get("$selectedItemInDesigner"))) {
      dataBus.remove("$selectedElementInDesigner");
    }
    dataBus.remove("$hoveredItemInDesigner");
    dataBus.remove("$hoveredElementInDesigner");
    dataBus.put("$selectedItemInDesigner", itemId, force);
    if (props.mdHelper != null) {
      // used to restore during undo/redo operation
      updateMetadataIn(JsArray.create("data", "selectedItemId"), itemId, false);
    }
  }

  public void selectNextItem(String itemId) {
    String id = props.mdHelper.getNextItemId(itemId);
    if (id != null) {
      selectItemInDesigner(id);
    }
  }

  public void selectParent(String itemId) {
    String id = getParentItemId(itemId);
    if (id != null)
      selectItemInDesigner(id);
  }

  public void selectPreviousItem(String itemId) {
    String id = props.mdHelper.getPreviousItemId(itemId);
    if (id != null) {
      selectItemInDesigner(id);
    }
  }

  public Object setData(String key, Object value) {
    Object val = pageCache.put(key, value);
    fireContextStoreChangedEvent();
    return val;
  }

  public void setPageCode(String pageCode) {
    StringMap<Object> record = pageRecords.get(pageId());
    record.put("pageCode", pageCode);
  }

  public void setPageName(String pageName) {
    StringMap<Object> record = pageRecords.get(pageId());
    record.put("pageName", pageName);
  }

  public boolean setState(Map<Object> md, StringMap<Object> partialState) {
    Map<Object> oldState = state;
    String itemId = itemId(md);
    changed = false;
    if (!state.has(itemId)) {
      state = state.set(itemId, partialState);
      changed = true;
    } else {
      StringMap<Object> oldObj = state.get(itemId);
      partialState.forEach((value, key, map) -> {
        if (!IOCommonUtils.isEqual(oldObj.get(key), partialState.get(key))) {
          changed = true;
          oldObj.put(key, partialState.get(key));
        }
      });
      if (changed) {
        state = state.set(itemId, oldObj);
      }
    }
    return changed;
  }

  public void clearAllSelectedViews() {
    state = state.withMutations(new WithMutationsCallback<Map<Object>>() {
      @Override
      public void doMutaion(Map<Object> collection) {
        collection.forEach((value, key) -> {
          collection.deleteWithPath(JsArray.create(key, "currentSearch"));
          return true;
        });
      }
    });
  }

  public final BaseProps setupPage(String pageId, JsPlainObj json, StringMap<Object> pageRecord) {
    try {
      if (props.mdHelper == null) {
        props.mdHelper = new StoreHelper(pageId, MetadataStore.fromJson(json, pageRecord, this));
        props.mdHelper.getUndoRedoHistory().add(props.mdHelper.getStore());
        pageRecords.put(pageId, pageRecord);
        this.backupMetadata();
      }
      props.md = props.mdHelper.rootMetaData();
      this.setCurrentPageId(pageId);

      return props;
    } catch (Throwable t) {
      handleException(t);
    }
    return new BaseProps();
  }

  public void setWindowsScrollerItemId(String windowsScrollerItemId) {
    this.windowsScrollerItemId = windowsScrollerItemId;
  }

  public void toggleDeveloperMode() {
    dataBus.remove("$selectedElementInDesigner");
    dataBus.remove("$hoveredItemInDesigner");
    dataBus.remove("$hoveredElementInDesigner");
    clearAllSelectedViews();
    if (isDeveloperMode()) {
      this.backupMetadata();
    } else {
      devModeToggleCount++;
      this.restoreMetadata();
    }
    setProfileValue("DEVELOPER_MODE", isDeveloperMode() ? "N" : "Y");
    fireStoreChangedEvent(false);
    if (isDeveloperMode()) {
      trackUserOnChange(false);
    } else if (!canUndo()) {
      trackUserOnChange(true);
    }
  }

  public void trackUserOnChange(boolean clearCache) {
    StringMap<Object> data = JsStringMap.create();
    data.put("pageId", pageId());
    data.put("userId", Session.get().getValue("userId"));
    Object name = Session.get().getValue("displayName");
    if (clearCache && currentUserisActiveUser) {
      data.put("clearCache", "Y");
    }
    if (name == null) {
      name = Session.get().getValue("userName");
    }
    data.put("name", name.toString());
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(data, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    ThenOnFulfilledCallbackFn<JsObject, JsObject> onFulfilled = new ThenOnFulfilledCallbackFn<JsObject, JsObject>() {
      @Override
      public IThenable<JsObject> onInvoke(JsObject response) {
        if (clearCache) {
          currentUserisActiveUser = false;
        } else if (response.hasOwnProperty("isChanged")) {
          StringMap<Object> json = (StringMap<Object>) response.valueOf();
          String value = json.get("isChanged").toString();
          if ("Y".equals(value)) {
            currentUserisActiveUser = false;
            Platform.get().showInfo("Active Development!",
                    json.get("changeBy") + " is making changes on this page past " + json.get("minutesBefore") + "m "
                            + json.get("secondsBefore") + "s.",
                    5d);
          } else {
            currentUserisActiveUser = true;
          }
        }
        return Promise.resolve(response);
      }
    };
    DomGlobal.fetch(Session.get().getAPIUrl("io-cache"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(json -> Promise.resolve((JsObject) json)).then(onFulfilled);
  }

  public void undo() {
    if (props.mdHelper.getUndoRedoHistory().canUndo()) {
      props.mdHelper.use(props.mdHelper.getUndoRedoHistory().undo());
      props.md = props.mdHelper.rootMetaData();
      fireStoreChangedEvent(false);
      String previousItemId = (String) getMetadataIn(JsArray.create("data", "selectedItemId"));
      if (previousItemId == null) {
        previousItemId = (String) dataBus.get("$selectedItemInDesigner");
        if (item(previousItemId) == null) {
          previousItemId = null;
        }
      }
      selectItemInDesigner(previousItemId, true);
    }
  }

  public Map<Object> updateMetadata(Map<Object> md, boolean undoable, String prop, Object value) {
    return updateMetadataById(itemId(md), undoable, prop, value);
  }

  public Map<Object> updateMetadataById(String itemId, boolean undoable, String prop, Object value) {
    try {
      if (itemId == null) {
        return null;
      }
      itemId = itemId.trim();
      if ("".equals(value)) {
        value = null;
      } else if (value instanceof String) {
        value = ((String) value).trim();
      }
      MetadataStore oldStore = props.mdHelper.getStore();
      props.mdHelper.use(MetadataStore.updateMetadata(props.mdHelper.getStore(), itemId, prop, value));
      props.md = props.mdHelper.rootMetaData();
      if (oldStore != props.mdHelper.getStore()) {
        fireStoreChangedEvent(undoable);
      }
      Map<Object> newMd = item(itemId);
      dataBus.put("$mdUpdated", newMd);
      return newMd;
    } catch (Throwable t) {
      handleException(t);
    }
    return null;
  }

  public void updateMetadataIn(Array path, Object value, boolean undoable) {
    try {
      MetadataStore oldStore = props.mdHelper.getStore();
      props.mdHelper.use(props.mdHelper.getStore().updateMetadataWithPath(path, value));
      props.md = props.mdHelper.rootMetaData();
      if (oldStore != props.mdHelper.getStore()) {
        fireStoreChangedEvent(undoable);
      }
    } catch (Throwable t) {
      handleException(t);
    }
  }

  public void updateUseExistingDataSourceItems(HashSet<String> itemIds, String dataSourceAlias) {
    try {
      if (itemIds.size() == 0) {
        return;
      }
      MetadataStore oldStore = props.mdHelper.getStore();
      props.mdHelper.use(oldStore.updateUseExistingDataSourceItems(itemIds, dataSourceAlias));
      props.md = props.mdHelper.rootMetaData();
      if (oldStore != props.mdHelper.getStore()) {
        fireStoreChangedEvent(false);
      }
    } catch (Throwable t) {
      handleException(t);
    }
  }

  public Array<String> getPageDataSourceAliasList() {
    return AbstractDataStore.getPageDataSourceAliasList(getPageState());
  }

  public Array<String> getPageComboDataSourceAliasList() {
    return AbstractDataStore.getPageComboDataSourceAliasList(getPageState());
  }

  public Array<String> getPageLOVDataSourceAliasList() {
    return AbstractDataStore.getPageLOVDataSourceAliasList(getPageState());
  }

  public Array<String> getPageAllDataSourceAliasList() {
    return AbstractDataStore.getPageAllDataSourceAliasList(getPageState());
  }

  public void audit(String operation) {
    if (InternetService.isOnlineMode()) {
      if (raUserAudit == null) {
        raUserAudit = this.createJSONStore("UserAudit", "$UserAudit");
      }
      StringMap<Object> row = JsStringMap.create();

      row.put("operation", operation);
      row.put("orgId", getSession().getValue("orgId"));
      row.put("roleUid", getSession().getValue("roleUid"));
      row.put("userId", getSession().getValue("userId"));
      row.put("pageCode", "edituseraudit");

      String pageId = getActualPageId();
      if (pageId == null) {
        pageId = "239";
      }
      row.put("pageUid", pageId);
      raUserAudit.saveRow(row);
    }
  }

  public Promise<Array<String>> getPrimaryKeys(String objectUid) {
    AbstractJSONStore store = createJSONStore("RaObjectAttributes", "$RaObjectAttributes");
    RestAPIRequest request = RestAPIRequest.create();
    request.data.set("objectUID", objectUid);
    request.data.set("primaryKey", "Y");
    request.limit = 20;
    return store.query(request, true).then(result -> {
      Array<StringMap<Object>> data = (Array<StringMap<Object>>) result;
      Array<String> primaryKeyAttrs = JsArray.create();
      if (data != null && data.getLength() > 0) {
        for (int i = 0; i < data.getLength(); i++) {
          primaryKeyAttrs.push(data.get(i).get("ioAttributeCode").toString());
        }
      }
      return Promise.resolve(primaryKeyAttrs);

    });

  }

  public boolean isItem(Map<Object> c) {
    String itemType = itemType(c);
    if (itemType == null || "io.Popover".equals(itemType) || "io.Pulse".equals(itemType)
            || itemType.startsWith("io.Trigger")) {
      return false;
    }
    return true;
  }

  public Double getChildrenSize(String itemId, boolean visibleOnly) {
    Map<Object> itemData = Platform.get().current().getMetadataById(itemId);
    if (itemData != null) {
      Object children = itemData.get("children");
      if (children instanceof List) {
        if (visibleOnly) {
          return getVisibleChildrenInternal((List<Map<Object>>) children, null, false).size;
        }
        return ((List<Map<Object>>) children).filter((c, i) -> isItem(c)).size;
      }
    }
    return null;
  }

  public boolean isAbstractPage() {
    Object isAbstract = this.getMetadataIn(JsArray.create("_page", "abstract"));
    return isAbstract != null && "Y".equals(isAbstract);
  }

  public HotKeyEventHandler getHandler(String key) {
    key = key.toUpperCase();
    return hotkeysListener.get(key);
  }

  public void addHotkeyListener(String hotKey, HotKeyEventHandler handler) {
    hotKey = hotKey.toUpperCase();
    hotkeysListener.put(hotKey, handler);
  }

  public void removeHotkeyListener() {
    hotkeysListener.clear();
  }

  public Object getBSStatus() {
    AbstractJSONStore store = createJSONStore("RAUtilityInternal", "$RAUtilityInternal");
    RestAPIRequest request = RestAPIRequest.create();
    request.params.set("mName", "GET_BS_STATUS");
    request.limit = 20;
    try {
      return store.query(request, true).then(result -> {
        Array<StringMap<Object>> data = (Array<StringMap<Object>>) result;
        StringMap<Object> status = (StringMap<Object>) data.get(0).get("serverStatus");
        Object bsStatus = status.get("map");
        return Promise.resolve(bsStatus);
      });
    } catch (Throwable t) {
      handleException(t);
    }
    return null;
  }
}
