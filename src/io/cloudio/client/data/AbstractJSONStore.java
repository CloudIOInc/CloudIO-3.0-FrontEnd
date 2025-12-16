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

import java.util.HashMap;

import elemental2.promise.Promise;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.data.StoreQueryCountMonitor.Job;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.metadata.EventBus;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.AbortError;
import io.cloudio.client.utils.IOCommonUtils;
import io.cloudio.shared.IOException;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public abstract class AbstractJSONStore extends EventBus implements AbstractStoreIface {

  private static HashMap<String, AbstractJSONStore> dataStoreCache = new HashMap<>();
  static final Array<StringMap<Object>> EMPTY_DATA = JsArray.create();
  StoreQueryCountMonitor queryCountMonitor = new StoreQueryCountMonitor();
  protected Promise<Object> currentPromise;
  public boolean hasMore = false;
  public final boolean raw = true;
  public final boolean plain = true;
  public boolean cacheResults = false;
  public boolean busy = false;
  public int currentQueryHash = -1;
  public double currentRecordIndex = 0;
  public boolean insertNewRowsOnTop = false;
  public Array<StringMap<Object>> data = EMPTY_DATA;
  public Array<StringMap<Object>> testData = EMPTY_DATA;
  public String dataSource;
  public String dataSourceAlias;
  boolean doAutoQuery = false;
  protected final String pageState = "JSON";
  public String queryMessage = "Fetching data...";
  public RestAPIRequest request;
  public boolean queried;
  public boolean disableMask;
  public boolean silentPost;
  public boolean silentFetch;
  public boolean doNotMonitorQueryRequest;
  private HashMap<Integer, Array<StringMap<Object>>> cache;
  public boolean paged = true;
  protected int runningQueryHash = -1;
  protected long from;
  private boolean paginationPending = false;
  public boolean updateCacheOnSave = false;

  public boolean isPaginationPending() {
    return paginationPending;
  }

  protected AbstractJSONStore(String dataSource, String dataSourceAlias) {
    this.dataSource = dataSource;
    this.dataSourceAlias = dataSourceAlias;
    request = RestAPIRequest.create();
  }

  @JsIgnore
  public static AbstractJSONStore get(String dataSourceAlias) {
    return dataStoreCache.get(dataSourceAlias);
  }

  @JsIgnore
  public static AbstractJSONStore create(String dataSource, String dataSourceAlias) {
    if (dataSource == null || dataSourceAlias == null) {
      throw new IOException("Developer Issue", "You must pass both dataSource & dataSourceAlias to create a JSONStore");
    }
    AbstractJSONStore store = dataStoreCache.get(dataSourceAlias);
    if (store == null) {
      store = StoreUtils.getJSONStoreInstance(dataSource, dataSourceAlias);
      dataStoreCache.put(dataSourceAlias, store);
    }
    return store;
  }

  /* Cache configs starts */
  protected void resetCurrentQueryHash() {
    currentQueryHash = -1;
  }

  protected void resetRunningQueryHash() {
    this.runningQueryHash = -1;
  }

  public void clear() {
    if (data.getLength() > 0) {
      data = EMPTY_DATA;
      resetCurrentQueryHash();
      fire("Store.AfterClear", null);
    }
  }

  private void ensureCache() {
    if (cache != null)
      return;
    cache = new HashMap<Integer, Array<StringMap<Object>>>();
  }

  public Promise<Object> cachedPromise(int queryHash, boolean force) {

    if ("test".equals(IOReactAPI.getIO().getNodeEnv())) {
      data = this.testData;
      fire("Store.AfterQuery", this.testData);
      return Promise.resolve(this.testData);
    }
    if (this.runningQueryHash == queryHash && this.currentPromise != null) {
      return this.currentPromise;
    }
    if (!force && currentQueryHash == queryHash) {
      // TODO: May have to just resolve the subset of data if offset > 0
      fire("Store.AfterQuery", data);
      return Promise.resolve(data);
    }
    if (!force && cacheResults) {
      ensureCache();
      Array<StringMap<Object>> cacheData = getCacheData(queryHash);
      if (cacheData != null) {
        data = cacheData;
        currentQueryHash = queryHash;
        fire("Store.AfterQuery", cacheData);
        return Promise.resolve(cacheData);
      }
    }
    if (!doNotMonitorQueryRequest && !queryCountMonitor.offer(new Job())) {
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
  /* Cache configs end */

  /* Store Config starts */
  public String getDataSource() {
    return dataSource;
  }

  public String getDataSourceAlias() {
    return dataSourceAlias;
  }

  public RestAPIRequest getRequest() {
    return request;
  }

  public double size() {
    return this.data.getLength();
  }

  public Promise<Object> refresh() {
    return this.query(this.request, true);
  }

  @JsMethod
  public Promise<Object> next() {
    if (!this.hasMore || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    this.request.offset = this.request.offset + this.request.limit;
    return this.query().then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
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
    return this.query().then(result -> {
      this.paginationPending = false;
      return Promise.resolve(result);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  public Object findValue(String key, Object value, String returnAttribute) {
    StringMap<Object> record = this.data.find(row -> IOCommonUtils.isEqual(row.get(key), value));
    if (record != null)
      return record.get(returnAttribute);
    return null;
  }

  /* Store Config ends */

  /* Record utils starts */
  public List<Object> getRawRecords() {
    return Immutable.List(data.map(row -> {
      Record r = Record.fromObject(null, row);
      r.status = Record.Status.Query;
      return r;
    }));
  }
  /* Record utils ends */

  /* Query config starts */
  public void setOrderBy(String orderBy) {
    this.request.orderBy = orderBy;
  }

  public void setRequest(RestAPIRequest request) {
    this.request = request;
  }

  public void setWhereClause(String wc) {
    this.request.whereClause = wc;
  }

  public void setWhereClauseParams(Array<Object> params) {
    this.request.whereClauseParams = params;
  }

  protected void prepareRequestForQuery(RestAPIRequest r) {
    if (r != null) {
      this.request = r;
    }
    if (request.whereClause != null && request.whereClause.trim().length() == 0) {
      request.whereClause = null;
    }
    request.sessionId = Session.get().getSessionId();
    String rc = StoreUtils.getRoleCode();
    if (rc != null) {
      request._rc = rc;
    }
  }

  @JsIgnore
  public Promise<Object> query() {
    return this.query(this.request, false);
  }

  public abstract Promise<Object> query(RestAPIRequest r, boolean force);
  /* Query config ends */

  /* Post/Save configs starts */
  protected void prepareForPost(Array<StringMap<Object>> list) {
    list.get(0).put("sessionId", Session.get().getSessionId());
    list.get(0).put("dataSource", getDataSource());
    String rc = StoreUtils.getRoleCode();
    if (rc != null) {
      list.get(0).put("_rc", rc);
    }
  }

  public Promise<StringMap<Object>> saveRow(StringMap<Object> row) {
    Array<StringMap<Object>> list = JsArray.create(row);
    return this.save(list).then(obj -> {
      Array<StringMap<Object>> data = (Array<StringMap<Object>>) obj;
      return Promise.resolve(data.get(0));
    });
  }

  public Promise<StringMap<Object>> deleteRow(StringMap<Object> row) {
    row.put("_rs", "D");
    Array<StringMap<Object>> list = JsArray.create(row);
    return this.save(list).then(obj -> {
      int index = this.data.indexOf(row);
      if (index != -1) {
        this.data.splice(index, 1);
      }
      Array<StringMap<Object>> data = (Array<StringMap<Object>>) obj;
      resetCurrentQueryHash();
      fire("Record.Delete", data.get(0));
      return Promise.resolve(data.get(0));
    });
  }

  public abstract Promise<Object> save(Array<StringMap<Object>> list);

  public Array<StringMap<Object>> getCacheData(int queryHash) {
    ensureCache();
    return cache.get(queryHash);
  }

  public void cacheData(int queryHash, Array<StringMap<Object>> responseData) {
    ensureCache();
    cache.put(queryHash, responseData);
  }
  /* Post/Save configs ends */

}