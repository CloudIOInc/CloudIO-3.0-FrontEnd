
package io.cloudio.client.data;

import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.utils.AbortError;
import io.cloudio.client.utils.IOError;

public class OfflineJSONStore extends AbstractJSONStore {

  private static final String UNEXPECTED_ERROR = "Unexpected Error!";

  private OfflineJSONStore(String dataSource, String dataSourceAlias) {
    super(dataSource, dataSourceAlias);
  }

  public static AbstractJSONStore get(String dataSource, String dataSourceAlias) {
    return new OfflineJSONStore(dataSource, dataSourceAlias);
  }

  public static boolean isOfflineJSONStore(String dsName, String dataSourceAlias) {
    String objectName = getTableName(dsName);
    /* Please add required platform Stores here as needed */
    if ("iosavedsearch".equals(objectName) || "ralanguages".equals(objectName)) {
      return true;
    }
    /* All platform store except the above list */
    if (dataSourceAlias.startsWith("$")) {
      return false;
    }
    return true;
  }

  private static String getTableName(String dsName) {
    if (dsName == null || dsName.trim().length() == 0) return null;
    if (dsName.startsWith("$") && dsName.trim().length() > 1) {
      dsName = dsName.substring(1);
    }
    return dsName.toLowerCase();
  }

  private String getObjectName(String dsName) {
    if (IOReactAPI.getIO().getStateService().current() != null) {
      JsStringMap md = JsHelper.getObjectProperty(IOReactAPI.getIO().getStateService().current(), "md");
      if (md != null) {
        String pageId = JsHelper.getObjectProperty(md, "pageId");
        if (request.data != null && request.data.hasKey("$mode$")
                && "offline".equalsIgnoreCase(request.data.getStr("$mode$")) && request.data.hasKey("$pageId$")) {
          pageId = request.data.getStr("$pageId$");
        }
        dsName = getTableName(dsName);
        if (pageId != null) {
          return pageId + "~" + dsName;
        }
      } else if ("Y".equals(this.request.loadOnStartup)) {
        dsName = getTableName(dsName);
        String pageId = this.request.data.getStr("$pageId$");
        if (pageId != null) {
          return pageId + "~" + dsName;
        }
      }
    }
    return null;
  }

  private ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>> queryFullFilled() {
    return new ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>>() {
      @Override
      public IThenable<Array<StringMap<Object>>> onInvoke(Object obj) {
        try {
          queried = true;
          busy = false;
          RestAPIResponse response = (RestAPIResponse) obj;
          Array<StringMap<Object>> responseData = (Array<StringMap<Object>>) response;
          if (!paged) {
            data = data.concat(responseData);
          } else {
            data = responseData;
          }
          if (responseData.getLength() >= request.limit) {
            hasMore = true;
          } else {
            hasMore = false;
          }
          fire("Store.AfterQuery", responseData);
          return Promise.resolve(data);
        } finally {
          if (!disableMask) {
            Platform.decreaseBusyCounter();
            Platform.get().fire("PostQuery", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
          }
        }
      }
    };
  }

  private boolean isConfiguredForOffline() {
    if (request.data != null && request.data.hasKey("$mode$")
            && "offline".equalsIgnoreCase(request.data.getStr("$mode$"))) {
      return true;
    }
    return false;
  }

  @Override
  public Promise<Object> query(RestAPIRequest r, boolean force) {

    prepareRequestForQuery(r);

    busy = true;
    if (!disableMask) {
      Platform.increaseBusyCounter();
      Platform.get().fire("PreQuery", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message", queryMessage));
    }

    String dsName = dataSource;
    if (dataSourceAlias != null && dataSourceAlias.trim().length() > 0) {
      dsName = dataSourceAlias;
    }
    String tableName = getObjectName(dsName);
    if (tableName == null) {
      String reason = "Found null for offline object name. PageId or Mode is not properly configured for [" + dsName
              + "]";
      if ("Y".equals(request.loadOnStartup)) {
        return Promise.reject(new IOError(UNEXPECTED_ERROR, reason, ""));
      } else {
        Platform.get().showError(UNEXPECTED_ERROR, reason);
        return Promise.reject(new AbortError());
      }
    }
    boolean isConfiguredForOffline = isConfiguredForOffline();
    if (tableName != null && isConfiguredForOffline) {

      /*
       * JSONStores are programmatic store they don't usually binds to a page or
       * acts as a normal DataStore to work with offline JsonStore request data
       * should contain $mode$:offline Or It should a Platform queried
       * JSONStore, So add the stores you need below.
       */

      return LocalDb.queryOfflineObject(tableName, request.filterConfigs, request.data, request.orderBy)
              .then(queryFullFilled()).catch_(reason -> {
                busy = false;
                if (!disableMask) {
                  Platform.decreaseBusyCounter();
                  Platform.get().fire("PostQuery",
                          JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "$error", reason));
                }

                String error = "Error fetching data from LocalDb for " + dataSource + "\n" + reason.toString();

                if ("Y".equals(request.loadOnStartup)) {
                  return Promise.reject(new IOError(UNEXPECTED_ERROR, error, ""));
                } else {
                  Platform.get().showError(UNEXPECTED_ERROR, reason);
                  return Promise.reject(new AbortError());
                }
              });
    } else {
      String reason = "The datasource " + dsName
              + " is not configured for offline usage, please review your 'Offline Rules'";
      if ("Y".equals(request.loadOnStartup)) {
        return Promise.reject(new IOError(UNEXPECTED_ERROR, reason, ""));
      } else {
        Platform.get().showError(UNEXPECTED_ERROR, reason);
        return Promise.reject(new AbortError());
      }
    }

  }

  private ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>> saveFullFill(
          Array<StringMap<Object>> list) {
    return new ThenOnFulfilledCallbackFn<Object, Array<StringMap<Object>>>() {
      @Override
      public IThenable<Array<StringMap<Object>>> onInvoke(Object obj) {
        try {
          busy = false;
          Array<StringMap<Object>> responseData = (Array<StringMap<Object>>) obj;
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
              fire("Store.AfterSave", list);
            }
          }
          return Promise.resolve(list);
        } finally {
          if (!disableMask) {
            Platform.decreaseBusyCounter();
            Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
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
    busy = true;
    if (!disableMask) {
      Platform.increaseBusyCounter();
      Platform.get().fire("PreSave",
              JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message", "Posting changes..."));
    }

    String dsName = dataSource;
    if (dataSourceAlias != null && dataSourceAlias.trim().length() > 0) {
      dsName = dataSourceAlias;
    }
    String objectName = getObjectName(dsName);
    /*
     * JSONStores are programmatic store they don't usually binds to a page or
     * acts as a normal DataStore to work with offline JsonStore request data
     * should contain $mode$:offline.
     */
    if ((objectName == null || objectName.trim().length() == 0)
            || !(request.data != null && request.data.hasKey("$mode$")
                    && request.data.getStr("$mode$").equalsIgnoreCase("offline"))) {
      String error = "Error posting data to LocalDb, " + dataSource + " is not configured for offline usage";
      Platform.get().showError(UNEXPECTED_ERROR, error);
      busy = false;
      if (!disableMask) {
        Platform.decreaseBusyCounter();
        Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
      }
      return Promise.resolve(list);
    }
    return LocalDb.saveOfflineObjects(objectName, list).then(saveFullFill(list)).catch_(reason -> {
      busy = false;
      if (!disableMask) {
        Platform.decreaseBusyCounter();
        Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "$error", reason));
      }
      Platform.get().showError(UNEXPECTED_ERROR,
              "Error posting data to LocalDb for " + dataSource + "\n" + reason.toString());
      return Promise.reject(new AbortError());
    });

  }

}
