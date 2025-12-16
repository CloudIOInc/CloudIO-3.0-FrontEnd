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

import java.util.Date;

import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.Window;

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
import io.cloudio.client.Console;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.AbortError;
import jsinterop.annotations.JsIgnore;
import jsinterop.base.JsPropertyMap;

public class OnlineDataStore extends AbstractDataStore {

  private static final String MASK_PAGE_ON_FETCH = "maskPageOnFetch";
  private static final String POST_QUERY = "PostQuery";
  private static final String PRE_QUERY = "PreQuery";
  private static final String POST_SAVE = "PostSave";
  private static final String SILENT_FETCH = "silentFetch";
  private static final String COUNT = "count";
  private static final String SILENT_FETCH_STORE_COUNT = "silentFetchStoreCount";
  private static final String SILENT_POST_STORE_COUNT = "silentPostStoreCount";
  private static final String $ERROR = "$error";
  private static final String SILENT = "silent";
  private static final String MASK_PAGE = "maskPage";
  private static final String NETWORK_ISSUE = "Network issue!";
  private static final String NETWORK_FETCH_ERROR = "Unable to fetch the data, please try again.";
  private static final String NETWORK_POST_ERROR = "Unable to post the data, please try again.";

  @JsIgnore
  AbstractJSONStore iOSqlQueryStats;

  private OnlineDataStore(String dataSource, String dataSourceAlias) {
    super(dataSource, dataSourceAlias);
  }

  public static AbstractDataStore get(String dataSource, String dataSourceAlias) {
    return new OnlineDataStore(dataSource, dataSourceAlias);
  }

  private RequestInit getRequestHeader(String requestString) {
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    if (requestStringPrefix != null
            && requestString.startsWith(requestStringPrefix)) {
      requestString = requestString.substring(requestStringPrefix.length());
    }
    requestInit.setBody(requestString);
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    return requestInit;
  }

  private ThenOnFulfilledCallbackFn<Object, List<Record>> onQueryFulfilled(int queryHash, QueryContext queryContext) {
    return new ThenOnFulfilledCallbackFn<Object, List<Record>>() {

      @Override
      public IThenable<List<Record>> onInvoke(Object obj) {
        try {
          RestAPIResponse response = (RestAPIResponse) obj;
          List<Record> data = null;
          totalLength = response.totalLength;
          data = makeRecordsFromServerData(response.data);
          if ((queryContext != null && queryContext.transactionParent != null)
                  || lastQueriedTransactionParentRecord != null) {
            Record parent;
            if (queryContext != null && queryContext.transactionParent != null) {
              parent = queryContext.transactionParent;
            } else {
              parent = lastQueriedTransactionParentRecord;
            }
            data = data.map((r, i) -> {
              r.setTransactionParent(parent);
              return r;
            });
          }

          if (queryContext != null && queryContext.parent != null) {
            queryContext.parent.setHasMore(data.size >= request.limit);
            queryContext.parent.addChildren(data);
            insertChildrenInternal(queryContext.parent, data);
          } else {
            if (data.size >= request.limit) {
              hasMore = true;
            } else {
              hasMore = false;
            }
            currentQueryHash = queryHash;
            if (!paged) {
              records = records.concat(data);
            } else {
              records = data;
            }
            if (cacheResults) {
              recordCache.put(queryHash, data);
            }
          }
          orignialRecords = records;
          fire("Store.AfterQuery", records);
          if (currentFilter != null) {
            applyQuickFilter();
          }
          resetCurrentRecordAfterQuery();
          return Promise.resolve(data);
        } finally {
          if (!isDisableMask(queryContext)) {
            String maskPageOnFetch = md.get(MASK_PAGE_ON_FETCH);
            String silentFetch = md.get(SILENT_FETCH);
            if ("Y".equals(maskPageOnFetch)) {
              Platform.decreaseMaskCounter();
            }
            if ("Y".equals(silentFetch)) {
              Platform.decreaseSilentFetchBusyCounter();
              Platform.get().fire(POST_QUERY,
                      JsPlainObj.$jsPlainObj(SILENT_FETCH_STORE_COUNT, Platform.silentFetchBusyCounter(), SILENT,
                              "Y".equals(silentFetch), MASK_PAGE, Platform.maskCounter()));
            } else {
              Platform.decreaseBusyCounter();
              Platform.get().fire(POST_QUERY,
                      JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), MASK_PAGE, Platform.maskCounter()));
            }
          }
        }
      }
    };
  }

  private ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>> onQueryFulfilledRaw(int queryHash,
          QueryContext queryContext) {
    return new ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>>() {
      @Override
      public IThenable<Array<StringMap<Object>>> onInvoke(Object obj) {
        try {
          RestAPIResponse response = (RestAPIResponse) obj;
          Array<StringMap<Object>> responseData = response.data;
          if (!paged) {
            data = data.concat(responseData);
          } else {
            data = responseData;
          }
          currentQueryHash = queryHash;
          if (data.getLength() >= OnlineDataStore.this.request.limit) {
            hasMore = true;
          } else {
            hasMore = false;
          }
          if (isComboCacheEnable()) {
            comboRawCache.put(queryHash, responseData);
          } else if (cacheResults) {
            rawCache.put(queryHash, responseData);
          }
          fire("Store.AfterQuery", responseData);
          resetCurrentRecordAfterQuery();
          return Promise.resolve(data);
        } finally {
          if (!isDisableMask(queryContext)) {
            String maskPageOnFetch = md.get(MASK_PAGE_ON_FETCH);
            String silentFetch = md.get(SILENT_FETCH);
            if ("Y".equals(maskPageOnFetch)) {
              Platform.decreaseMaskCounter();
            }
            if ("Y".equals(silentFetch)) {
              Platform.decreaseSilentFetchBusyCounter();
              Platform.get().fire(POST_QUERY,
                      JsPlainObj.$jsPlainObj(SILENT_FETCH_STORE_COUNT, Platform.silentFetchBusyCounter(), SILENT,
                              "Y".equals(silentFetch), MASK_PAGE, Platform.maskCounter()));
            } else {
              Platform.decreaseBusyCounter();
              Platform.get().fire(POST_QUERY,
                      JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), MASK_PAGE, Platform.maskCounter()));
            }
          }
        }
      }
    };
  }

  @Override
  public Promise<Object> queryContinue(RestAPIRequest r, boolean force, boolean resetOffset,
          final QueryContext queryContext) {
    if (r != null) {
      this.request = r;
    }

    prepareRequestForQuery(resetOffset);

    this.url = Window.Location.getHash();

    // if (this.defaultWhereClause != null) {
    // request.whereClauseParams = JsArray.create();
    // try {
    // request.whereClause = Util.parseWhereClause(this.defaultWhereClause,
    // request.whereClauseParams, this);
    // } catch (Exception e) {
    // Platform.get().handleException(e);
    // return Promise.reject(e.getMessage());
    // }
    // }
    RestAPIRequest clonedRequest = null;
    if (queryContext != null) {
      if (queryContext.data != null) {
        clonedRequest = JsHelper.clone(request);
        clonedRequest.data = JsHelper.merge(clonedRequest.data, queryContext.data);
      }
      if (queryContext.transactionParent != null) {
        // Retaining this for filter Queries.
        this.lastQueriedTransactionParentRecord = queryContext.transactionParent;
      }
      if (queryContext.parent != null) {
        clonedRequest = clonedRequest != null ? clonedRequest : JsHelper.clone(request);
        clonedRequest.parent = queryContext.parent.getAsJsPlainObj();
        clonedRequest.offset = queryContext.parent.children != null ? (int) queryContext.parent.children.size : 0;
      }
    }

    if (clonedRequest == null) {
      clonedRequest = request;
    }

    // do not change request after this line
    String requestString = (requestStringPrefix == null ? "" : requestStringPrefix)
            + JSON.stringify(clonedRequest, null, 0);
    int queryHash = requestString.hashCode();

    Promise<Object> cachedPromise = cachedPromise(queryHash, force);
    if (cachedPromise != null) return cachedPromise;

    RequestInit requestInit = getRequestHeader(requestString);

    // DomGlobal.console.log(requestInit);
    // request.url = url + dataSource;
    // request.body = JSON.stringify(this.request, null, 0);
    busy = true;
    if (!isDisableMask(queryContext)) {
      String maskPageOnFetch = md.get(MASK_PAGE_ON_FETCH);
      String silentFetch = md.get(SILENT_FETCH);
      if ("Y".equals(maskPageOnFetch)) {
        Platform.increaseMaskCounter();
      }
      if ("Y".equals(silentFetch)) {
        Platform.increaseSilentFetchBusyCounter();
        Platform.get().fire(PRE_QUERY,
                JsPlainObj.$jsPlainObj(SILENT_FETCH_STORE_COUNT, Platform.silentFetchBusyCounter(), "message",
                        queryMessage,
                        MASK_PAGE, Platform.maskCounter(), SILENT, "Y".equals(silentFetch)));
      } else {
        Platform.increaseBusyCounter();
        Platform.get().fire(PRE_QUERY, JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), "message", queryMessage,
                MASK_PAGE, Platform.maskCounter()));
      }
    }
    from = new Date().getTime();

    Timer thresholdTracker = StoreUtils.startOfflineQueryThresholdTimer();

    this.runningQueryHash = queryHash;

    fire("Store.Busy", this);

    queryCounter++;
    final int currentQueryCounter = queryCounter;
    this.paginationPending = true;

    this.currentPromise = DomGlobal.fetch(Session.get().getAPIUrl("api/" + dataSource), requestInit).then(response -> {

      StoreUtils.cancelOfflineQueryThresholdTimer(thresholdTracker, false);

      if (currentQueryCounter != queryCounter && (queryContext == null || !queryContext.skipQueryCheck)) {
        // Old result. Ignore it
        return Promise.reject(new AbortError());
      }

      busy = false;
      this.paginationPending = false;
      resetRunningQueryHash(queryHash);
      queryExecuted = true;
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response.statusText);
      }
    }).then(json -> {
      long to = new Date().getTime();
      RestAPIResponse response = (RestAPIResponse) json;
      response.wire = to - from - response.elapsed;
      IOReactAPI.getIO().recentSQLs().processQuery(response, dataSourceAlias, pageState);
      Double orgId = Double.parseDouble(Session.get().getValue("orgId").toString());
      if ("Y".equals(Platform.get().getProfileValue("SQL_LOGGER_STATS")) && response.sql != null && orgId >= 1d) {
        Session session = Session.get();
        if (iOSqlQueryStats == null) {
          iOSqlQueryStats = AbstractJSONStore.create("IOSqlQueryStats", "IOSqlQueryStats");
          iOSqlQueryStats.disableMask = true;
        }
        response.wire = to - from - response.elapsed;
        StringMap<Object> row = JsStringMap.create();
        row.put("sqlUid", IOReactAPI.getIO().uuid());
        row.put("sqlQuery", response.sql);
        row.put("orgId", session.getValue("orgId"));
        row.put("userId", session.getValue("userId"));
        row.put("sessionId", session.getSessionId());
        row.put("queryContext", "{\"fromDs\":\"" + response.dataSource + "\"}");
        row.put("serverTime", response.elapsed);
        row.put("wireTime", response.wire);
        row.put("queryTime", response.queryElapsed);
        iOSqlQueryStats.saveRow(row);
      }

      if (JsHelper.hasProperty(json, $ERROR)) {
        IOReactAPI.getIO().recentSQLs().processQueryFailure(response, dataSourceAlias, pageState);
        Platform.get().showError(response.errorTitle, response.errorMessage, true);
        if (response.isSessionExpired() && IOReactAPI.getIO().getStateService().getCurrentStateName() != "login") {
          IOReactAPI.getIO().getStateService().go("login", null);
        }
        return Promise.reject(new AbortError());
      }
      if (request.offset == 0 && (queryContext == null || queryContext.parent == null)) {
        this.forceClear(true);
      }
      // currentQueryHash = queryHash;
      return Promise.resolve(response);
    }).then(raw ? onQueryFulfilledRaw(queryHash, queryContext) : onQueryFulfilled(queryHash, queryContext))
            .catch_(reason -> {
              if (currentQueryCounter == queryCounter) {
                busy = false;
                resetRunningQueryHash(queryHash);
              }
              // fire busy so that the grid will stop showing the wave (loading
              // indicator)
              fire("Store.Busy", this);
              if (reason instanceof RestAPIResponse) {
                IOReactAPI.getIO().recentSQLs().processQueryFailure((RestAPIResponse) reason, dataSourceAlias,
                        pageState);
              }
              if (!isDisableMask(queryContext)) {
                String maskPageOnFetch = md.get(MASK_PAGE_ON_FETCH);
                String silentFetch = md.get(SILENT_FETCH);
                if ("Y".equals(maskPageOnFetch)) {
                  Platform.decreaseMaskCounter();
                }
                if ("Y".equals(silentFetch)) {
                  Platform.decreaseSilentFetchBusyCounter();
                  Platform.get().fire(POST_QUERY,
                          JsPlainObj.$jsPlainObj(SILENT_FETCH_STORE_COUNT, Platform.silentFetchBusyCounter(), $ERROR,
                                  reason,
                                  SILENT,
                                  "Y".equals(silentFetch), MASK_PAGE,
                                  Platform.maskCounter()));
                } else {
                  Platform.decreaseBusyCounter();
                  Platform.get().fire(POST_QUERY,
                          JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), $ERROR, reason,
                                  MASK_PAGE,
                                  Platform.maskCounter()));
                }
              }

              if (!Util.isAbortError(reason) && !JsHelper.hasProperty(reason, $ERROR)
                      && (currentQueryCounter == queryCounter
                              || (queryContext != null && queryContext.skipQueryCheck))) {
                String errTitle = "Unexpected Error!";
                String errMsg = "Error fetching data from " + Session.get().getAPIUrl("api/" + dataSource) + "\n"
                        + reason.toString();
                if (reason != null && reason.toString().contains("Failed to fetch")) {
                  errTitle = NETWORK_ISSUE;
                  errMsg = NETWORK_FETCH_ERROR;
                }
                Platform.get().showError(errTitle, errMsg);
                return Promise.reject(new AbortError());
              }
              return Promise.reject(reason);
            });

    if (this.isComboCacheEnable()) {
      comboRunningQueryHashPromise.put(queryHash, currentPromise);
    }
    return currentPromise;

  }

  private boolean isDisableMask(QueryContext queryContext) {
    if (this.lovStore || (queryContext != null && queryContext.disableMask)) {
      return true;
    }
    return false;
  }

  /*
   * This is also called from Transaction.js
   */
  @Override
  public ThenOnFulfilledCallbackFn<Object, List<Record>> getOnFulfilled(final List<Record> dirtyRecords,
          final double from, boolean validate) {
    return new ThenOnFulfilledCallbackFn<Object, List<Record>>() {
      @Override
      public IThenable<List<Record>> onInvoke(Object json) {
        try {
          toggleSavePending(dirtyRecords, false);
          toggleSaveCompleted(dirtyRecords, true);
          Array<StringMap<Object>> data = (Array<StringMap<Object>>) json;
          long to = new Date().getTime();
          Array<Record> array = JsArray.create();
          Array<Record> deletedArray = JsArray.create();
          Array<Record> insertedArray = JsArray.create();
          Array<Record> updatedArray = JsArray.create();
          Array<Record> validatedArray = JsArray.create();
          final SaveStatus status = new SaveStatus();
          if (data.getLength() > 0) {
            data.get(0).put("wire",
                    new Double(to - from - Double.parseDouble((String) data.get(0).get("_elapsed"))).doubleValue());
            IOReactAPI.getIO().recentSQLs().processPost(data, dataSourceAlias, pageState);
            deletedRecords = EMPTY_RECORDS;
            records = records.withMutations(mutableRecords -> {
              dirtyRecords.forEach((record, index) -> {
                if (record.isDelete()) {
                  deletedArray.push(record);
                  status.deleteCount++;
                  return true;
                }
                if (record.isInsert()) {
                  insertedArray.push(record);
                  status.insertCount++;
                } else if (record.isValidate()) {
                  validatedArray.push(record);
                  status.validateCount++;
                } else {
                  updatedArray.push(record);
                  status.updateCount++;
                }
                double rindex = records.indexOf(record.getInner());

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
            if (status.validateCount == 0) {
              // #2476 fix. For sever validate call, we can't be able
              // to reset the store if we re-assign the records to original
              // records.
              orignialRecords = records;
            }
          } else {
            IOReactAPI.getIO().recentSQLs().processPost(data, dataSourceAlias, pageState);
          }
          resetCurrentQueryHash(true);
          List<Record> savedRecords = Immutable.List(array);
          status.savedRecords = savedRecords;
          List<Record> insertedRecords = Immutable.List(insertedArray);
          status.insertedRecords = insertedRecords;
          List<Record> updatedRecords = Immutable.List(updatedArray);
          status.updatedRecords = updatedRecords;
          List<Record> deletedRecords = Immutable.List(deletedArray);
          status.deletedRecords = deletedRecords;
          List<Record> validatedRecords = Immutable.List(validatedArray);
          status.validatedRecords = validatedRecords;
          fire("Store.AfterSave", status);
          callWhenFree(json);
          return Promise.resolve(savedRecords);
        } finally {
          String maskPageOnPost = md.get("maskPageOnPost");
          String silentPost = md.get("silentPost");
          if ("Y".equals(maskPageOnPost)) {
            Platform.decreaseMaskCounter();
          }
          if ("Y".equals(silentPost)) {
            Platform.decreaseSilentPostBusyCounter();
            Platform.get().fire(POST_SAVE,
                    JsPlainObj.$jsPlainObj(SILENT_POST_STORE_COUNT, Platform.silentPostBusyCounter(), SILENT,
                            "Y".equals(silentPost), MASK_PAGE, Platform.maskCounter()));
          } else {
            Platform.decreaseBusyCounter();
            Platform.get().fire(POST_SAVE, JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), SILENT,
                    "Y".equals(md.get("silentServerValidate")) && validate, MASK_PAGE, Platform.maskCounter()));
          }
        }
      }
    };
  }

  @Override
  public Promise<Object> getOnError(Object reason, boolean validate) {
    busy = false;
    fire("Store.Busy", this);
    String maskPageOnPost = md.get("maskPageOnPost");
    String silentPost = md.get("silentPost");
    if ("Y".equals(maskPageOnPost)) {
      Platform.decreaseMaskCounter();
    }
    if("Y".equals(silentPost)) {
      Platform.decreaseSilentPostBusyCounter();
      Platform.get().fire(POST_SAVE, JsPlainObj.$jsPlainObj(SILENT_POST_STORE_COUNT, Platform.silentPostBusyCounter(), SILENT,
              "Y".equals(silentPost), MASK_PAGE, Platform.maskCounter()));
    } else {
      Platform.decreaseBusyCounter();
      Platform.get().fire(POST_SAVE, JsPlainObj.$jsPlainObj(COUNT, Platform.busyCounter(), $ERROR, reason, SILENT,
              "Y".equals(md.get("silentServerValidate")) && validate, MASK_PAGE, Platform.maskCounter()));
    }
    if (!Util.isAbortError(reason) && !JsHelper.hasProperty(reason, $ERROR)) {
      String errTitle = "Unexpected Error!";
      String errMsg = "Error posting data from " + Session.get().getAPIUrl("api/" + dataSource) + "\n"
              + reason.toString();
      if (reason != null && reason.toString().contains("Failed to fetch")) {
        errTitle = NETWORK_ISSUE;
        errMsg = NETWORK_POST_ERROR;
      }
      Platform.get().showError(errTitle, errMsg);
      return Promise.reject(new AbortError());
    }
    return Promise.reject(reason);
  }

  @Override
  public Promise<Object> saveAllInternal(final List<Record> recs, boolean validate) {
    // Send only save pending and skip already saved records
    List<Record> dirtyRecords = recs.filter((r, i) -> (!r.isSavePending() && !r.isSaveCompleted()));
    if (dirtyRecords.size == 0)
      return Promise.resolve(dirtyRecords);

    startSaveAll(validate);

    // set save pending to avoid posting same record(s) multiple times
    toggleSavePending(dirtyRecords, true);

    fire("Store.Busy", this);
    long from = new Date().getTime();
    Array<StringMap<Object>> list = dirtyRecords.filter((r, i) -> r.isSavePending()).map((r, i) -> r.toJS()).toJSON();
    prepareForPost(list);

    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(list, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    return DomGlobal.fetch(Session.get().getAPIUrl("api/" + dataSource + "/post"), requestInit).then(response -> {
      busy = false;
      toggleSavePending(dirtyRecords, false);
      toggleSaveCompleted(dirtyRecords, true);

      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response.statusText);
      }
    }).then(json -> {
      toggleSavePending(dirtyRecords, false);
      toggleSaveCompleted(dirtyRecords, true);
      if (JsHelper.hasProperty(json, $ERROR)) {
        IOReactAPI.getIO().recentSQLs().processQueryFailure((RestAPIResponse) json, dataSourceAlias, pageState);
        Platform.get().showError(JsHelper.getObjectProperty(json, "errorTitle"),
                JsHelper.getObjectProperty(json, "errorMessage"), true);
        if ("Y".equals(JsHelper.getObjectProperty(json, "sessionExpired"))
                && IOReactAPI.getIO().getStateService().getCurrentStateName() != "login") {
          IOReactAPI.getIO().getStateService().go("login", null);
        }
        callWhenFree(json);
        return Promise.reject(new AbortError());
      }
      // Call validateSessionFull on preferences save to update local storage
      // with latest session
      if ("IOPreferences".equals(dataSource) || "RaProfileView".equals(dataSource)
              || "RaProfileConfig".equals(dataSource)) {
        return Platform.get().getSession().validateSessionFull().then(res -> {
          if (JsHelper.hasProperty(res, $ERROR)) {
            String title = "Failed to reload profiles - " + JsHelper.getObjectProperty(res, "errorTitle");
            Platform.get().showError(title, JsHelper.getObjectProperty(res, "errorMessage"), true);
          } else {
            Platform.get().showSuccess("Success", "Profiles reloaded successfully ", 5d);
          }
          return Promise.resolve((Array<StringMap<Object>>) json);
        });
      }
      return Promise.resolve((Array<StringMap<Object>>) json);
    }).then(getOnFulfilled(dirtyRecords, from, validate)).catch_(reason -> {
      toggleSavePending(dirtyRecords, false);
      toggleSaveCompleted(dirtyRecords, false);
      return getOnError(reason, validate);
    });
  }

  public void toggleSavePending(final List<Record> dirtyRecords, boolean savePending) {
    dirtyRecords.forEach((r, i) -> {
      r.setSavePending(savePending);
      return true;
    });

  }

  public void toggleSaveCompleted(final List<Record> dirtyRecords, boolean saveCompleted) {
    dirtyRecords.forEach((r, i) -> {
      r.setSaveCompleted(saveCompleted);
      return true;
    });
  }
}