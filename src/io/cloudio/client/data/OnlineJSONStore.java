
package io.cloudio.client.data;

import java.util.Date;

import com.google.gwt.user.client.Timer;

import elemental2.dom.DomGlobal;
import elemental2.dom.RequestInit;
import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import gwt.interop.utils.client.JSON;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.AbortError;
import jsinterop.base.JsPropertyMap;

public class OnlineJSONStore extends AbstractJSONStore {

  private static final String NETWORK_ISSUE = "Network issue!";
  private static final String NETWORK_FETCH_ERROR = "Unable to fetch the data, please try again.";
  private static final String NETWORK_POST_ERROR = "Unable to post the data, please try again.";

  private OnlineJSONStore(String dataSource, String dataSourceAlias) {
    super(dataSource, dataSourceAlias);
  }

  public static AbstractJSONStore get(String dataSource, String dataSourceAlias) {
    return new OnlineJSONStore(dataSource, dataSourceAlias);
  }

  private RequestInit getRequestHeader(String requestString) {
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(requestString);
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    return requestInit;
  }

  private ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>> onFulfilledRaw(int queryHash) {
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
          if (response.data.getLength() >= request.limit) {
            hasMore = true;
          } else {
            hasMore = false;
          }
          if (cacheResults) {
            cacheData(queryHash, responseData);
          }
          fire("Store.AfterQuery", responseData);
          return Promise.resolve(data);
        } finally {
          if (!disableMask) {
            if (silentFetch) {
              Platform.decreaseSilentFetchBusyCounter();
              Platform.get().fire("PostQuery",
                      JsPlainObj.$jsPlainObj("silentFetchStoreCount", Platform.silentFetchBusyCounter(),"silent",silentFetch));
            } else {
              Platform.decreaseBusyCounter();
              Platform.get().fire("PostQuery", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
            }
          }
        }
      }
    };
  }

  @Override
  public Promise<Object> query(RestAPIRequest r, boolean force) {

    prepareRequestForQuery(r);

    // do not change request after this line
    String requestString = JSON.stringify(request, null, 0);
    final int queryHash = requestString.hashCode();

    Promise<Object> cachedPromise = cachedPromise(queryHash, force);
    if (cachedPromise != null) return cachedPromise;

    RequestInit requestInit = getRequestHeader(requestString);

    busy = true;
    fire("Store.Busy", this);

    if (!disableMask) {
      if (silentFetch) {
        Platform.increaseSilentFetchBusyCounter();
        Platform.get().fire("PreQuery", JsPlainObj.$jsPlainObj("silentFetchStoreCount",
                Platform.silentFetchBusyCounter(), "message", queryMessage, "silent", silentFetch));
      } else {
        Platform.increaseBusyCounter();
        Platform.get().fire("PreQuery",
                JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message", queryMessage));
      }
    }
    from = new Date().getTime();

    Timer thresholdTracker = StoreUtils.startOfflineQueryThresholdTimer();
    this.runningQueryHash = queryHash;
    this.currentPromise = DomGlobal.fetch(Session.get().getAPIUrl("api/" + dataSource), requestInit).then(response -> {
      queried = true;
      StoreUtils.cancelOfflineQueryThresholdTimer(thresholdTracker, false);
      busy = false;
      resetRunningQueryHash();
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
      if (JsHelper.hasProperty(json, "$error")) {
        IOReactAPI.getIO().recentSQLs().processQueryFailure(response, dataSourceAlias, pageState);
        Platform.get().showError(response.errorTitle, response.errorMessage, true);
        if (response.isSessionExpired() && IOReactAPI.getIO().getStateService().getCurrentStateName() != "login") {
          IOReactAPI.getIO().getStateService().go("login", null);
        }
        if ("Y".equals(request.loadOnStartup)) {
          return Promise.reject(response);
        } else {
          return Promise.reject(new AbortError());
        }
      }
      if (request.offset == 0) {
        this.clear();
      }
      return Promise.resolve(response);
    }).then(onFulfilledRaw(queryHash)).catch_(reason -> {
      resetRunningQueryHash();
      busy = false;
      if (reason instanceof RestAPIResponse) {
        IOReactAPI.getIO().recentSQLs().processQueryFailure((RestAPIResponse) reason, dataSourceAlias, pageState);
      }
      if (!disableMask) {
        if (silentFetch) {
          Platform.decreaseSilentFetchBusyCounter();
          Platform.get().fire("PostQuery",
                  JsPlainObj.$jsPlainObj("silentFetchStoreCount", Platform.silentFetchBusyCounter(), "$error", reason,"silent",silentFetch));
        } else {
          Platform.decreaseBusyCounter();
          Platform.get().fire("PostQuery", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "$error", reason));
        }
      }
      if (!Util.isAbortError(reason) && !JsHelper.hasProperty(reason, "$error")) {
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

    return this.currentPromise;
  }

  private RequestInit getrequestHeaderForSave(Array<StringMap<Object>> list) {
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(list, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    return requestInit;
  }

  private ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>> onFullFillSave(Array<StringMap<Object>> list) {
    return new ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>>() {
      @Override
      public IThenable<Array<StringMap<Object>>> onInvoke(Object obj) {
        try {
          Array<StringMap<Object>> responseData = (Array<StringMap<Object>>) obj;
          long to = new Date().getTime();
          if (responseData.getLength() > 0) {
            boolean isDel = list.filter(r -> !"D".equals(r.get("_rs"))).getLength() == 0;
            if (!isDel) {
              Array<StringMap<Object>> newRows = JsArray.create();
              for (int i = 0; i < list.getLength(); i++) {
                StringMap<Object> r = list.get(i);
                int idx = data.indexOf(r);
                StringMap<Object> sr = responseData.get(i);
                if (idx != -1) {
                  JsHelper.assign(r, sr);
                } else {
                  JsHelper.assign(r, sr);
                  newRows.push(r);
                }
              }
              if (newRows.getLength() > 0) {
                data = insertNewRowsOnTop ? newRows.concat(data) : data.concat(newRows);
              }
              if (cacheResults && updateCacheOnSave) {
                cacheData(currentQueryHash, data);
              }
              resetCurrentQueryHash();
              fire("Store.AfterSave", list);
            }
            responseData.get(0).put("wire",
                    new Long(to - from - Long.parseLong((String) responseData.get(0).get("_elapsed"))).doubleValue());
          }
          IOReactAPI.getIO().recentSQLs().processPost(responseData, dataSourceAlias, pageState);
          return Promise.resolve(list);
        } finally {
          if (!disableMask) {
            if (silentPost) {
              Platform.decreaseSilentPostBusyCounter();
              Platform.get().fire("PostSave",
                      JsPlainObj.$jsPlainObj("silentPostStoreCount", Platform.silentPostBusyCounter(), "silent",
                              silentPost, "maskPage", Platform.maskCounter()));
            } else {
              Platform.decreaseBusyCounter();
              Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
            }
          }
        }
      }
    };
  }

  @Override
  public Promise<Object> save(Array<StringMap<Object>> list) {
    if (list.getLength() == 0)
      return Promise.resolve(list);
    prepareForPost(list);

    RequestInit requestInit = getrequestHeaderForSave(list);
    from = new Date().getTime();
    busy = true;
    boolean silentPost = this.silentPost;
    fire("Store.Busy", this);
    if (!disableMask) {
      if (silentPost) {
        Platform.increaseSilentPostBusyCounter();
        Platform.get().fire("PreSave",
                JsPlainObj.$jsPlainObj("silentPostStoreCount", Platform.silentPostBusyCounter(), "message",
                        "Posting changes...",
                        "maskPage", Platform.maskCounter(), "silent", silentPost));
      } else {
        Platform.increaseBusyCounter();
        Platform.get().fire("PreSave",
                JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message", "Posting changes..."));
      }
    }

    return DomGlobal.fetch(Session.get().getAPIUrl("api/" + dataSource + "/post"), requestInit).then(response -> {
      busy = false;
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response.statusText);
      }
    }).then(json -> {
      if (JsHelper.hasProperty(json, "$error")) {
        IOReactAPI.getIO().recentSQLs().processQueryFailure((RestAPIResponse) json, dataSourceAlias, pageState);
        Platform.get().showError(JsHelper.getObjectProperty(json, "errorTitle"),
                JsHelper.getObjectProperty(json, "errorMessage"), true);
        if ("Y".equals(JsHelper.getObjectProperty(json, "sessionExpired"))
                && IOReactAPI.getIO().getStateService().getCurrentStateName() != "login") {
          IOReactAPI.getIO().getStateService().go("login", null);
        }
        return Promise.reject(new AbortError());
      }
      return Promise.resolve((Array<StringMap<Object>>) json);
    }).then(onFullFillSave(list)).catch_(reason -> {
      busy = false;
      if (!disableMask) {
        if (silentPost) {
          Platform.decreaseSilentPostBusyCounter();
          Platform.get().fire("PostSave",
                  JsPlainObj.$jsPlainObj("silentPostStoreCount", Platform.silentPostBusyCounter(), "silent",
                          silentPost, "maskPage", Platform.maskCounter()));
        } else {
          Platform.decreaseBusyCounter();
          Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "$error", reason));
        }
      }
      if (!Util.isAbortError(reason) && !JsHelper.hasProperty(reason, "$error")) {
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
    });
  }

}
