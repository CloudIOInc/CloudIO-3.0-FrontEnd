
package io.cloudio.client.data;

import java.util.Date;

import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.utils.AbortError;

public class OfflineDataStore extends AbstractDataStore {

  private OfflineDataStore(String dataSource, String dataSourceAlias) {
    super(dataSource, dataSourceAlias);
  }

  public static AbstractDataStore get(String dataSource, String dataSourceAlias) {
    return new OfflineDataStore(dataSource, dataSourceAlias);
  }

  private String getOfflineTableName(String dsName) {
    if (IOReactAPI.getIO().getStateService().current() != null) {
      JsStringMap md = JsHelper.getObjectProperty(IOReactAPI.getIO().getStateService().current(), "md");
      if (md != null) {
        String pageId = JsHelper.getObjectProperty(md, "pageId");
        if (dsName.startsWith("$") && dsName.trim().length() > 1) {
          dsName = dsName.substring(1);
        }
        dsName = dsName.toLowerCase();
        if (pageId != null) {
          return pageId + "~" + dsName;
        }
      }
    }
    return null;
  }

  private ThenOnFulfilledCallbackFn<Object, List<Record>> onQueryFulfilled(QueryContext queryContext) {
    return new ThenOnFulfilledCallbackFn<Object, List<Record>>() {

      @Override
      public IThenable<List<Record>> onInvoke(Object obj) {
        try {
          busy = false;
          RestAPIResponse response = (RestAPIResponse) obj;
          List<Record> data = makeRecordsFromServerData((Array<StringMap<Object>>) response);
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
            if (!paged) {
              records = records.concat(data);
            } else {
              records = data;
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
          Platform.decreaseBusyCounter();
          Platform.get().fire("PostQuery", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
        }
      }
    };
  }

  @Override
  public Promise<Object> queryContinue(RestAPIRequest r, boolean force, boolean resetOffset,
          QueryContext queryContext) {
    if (r != null) {
      this.request = r;
    }
    prepareRequestForQuery(resetOffset);
    String dsName = dataSource;
    if (dataSourceAlias != null && dataSourceAlias.trim().length() > 0) {
      dsName = dataSourceAlias;
    }
    RestAPIRequest clonedRequest = null;
    if (queryContext != null && queryContext.data != null) {
      clonedRequest = JsHelper.clone(request);
      clonedRequest.data = JsHelper.merge(clonedRequest.data, queryContext.data);
    } else {
      clonedRequest = request;
    }

    String tableName = getOfflineTableName(dsName);
    return LocalDb.queryOfflineObject(tableName, clonedRequest.filterConfigs, clonedRequest.data, clonedRequest.orderBy)
            .then(onQueryFulfilled(queryContext)).catch_(reason -> {
              busy = false;
              fire("Store.Busy", this);
              Platform.get().showError("Unexpected Error!",
                      "Error fetching data from LocalDb for " + dataSource + "\n" + reason.toString());
              return Promise.reject(new AbortError());
            });
  }

  @Override
  public ThenOnFulfilledCallbackFn<Object, List<Record>> getOnFulfilled(final List<Record> dirtyRecords,
          final double from, boolean validate) {
    return new ThenOnFulfilledCallbackFn<Object, List<Record>>() {
      @Override
      public IThenable<List<Record>> onInvoke(Object json) {
        try {
          Array<StringMap<Object>> data = (Array<StringMap<Object>>) json;
          Array<Record> array = JsArray.create();
          Array<Record> deletedArray = JsArray.create();
          Array<Record> insertedArray = JsArray.create();
          Array<Record> updatedArray = JsArray.create();
          final SaveStatus status = new SaveStatus();
          if (data.getLength() > 0) {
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
                } else {
                  updatedArray.push(record);
                  status.updateCount++;
                }
                Record savedRecord = record.commit(Immutable.Map(data.get((int) index)));
                array.push(savedRecord);
                double rindex = records.indexOf(record);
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
            orignialRecords = records;
          }
          List<Record> savedRecords = Immutable.List(array);
          List<Record> insertedRecords = Immutable.List(insertedArray);
          status.insertedRecords = insertedRecords;
          List<Record> updatedRecords = Immutable.List(updatedArray);
          status.updatedRecords = updatedRecords;
          List<Record> deletedRecords = Immutable.List(deletedArray);
          status.deletedRecords = deletedRecords;
          fire("Store.AfterSave", status);
          return Promise.resolve(savedRecords);
        } finally {
          Platform.decreaseBusyCounter();
          Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter()));
        }
      }
    };
  }

  @Override
  public Promise<Object> getOnError(Object reason, boolean validate) {
    busy = false;
    fire("Store.Busy", this);
    Platform.decreaseBusyCounter();
    Platform.get().fire("PostSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "$error", reason));
    Platform.get().showError("Unexpected Error!",
            "Error posting data to LocalDb for " + dataSource + "\n" + reason.toString());
    return Promise.reject(new AbortError());
  }

  @Override
  public Promise<Object> saveAllInternal(List<Record> dirtyRecords, boolean validate) {
    if (dirtyRecords.size == 0)
      return Promise.resolve(dirtyRecords);
    startSaveAll(validate);

    Array<StringMap<Object>> list = dirtyRecords.map((r, i) -> r.getMap()).toJS();
    prepareForPost(list);

    String dsName = dataSource;
    if (dataSourceAlias != null && dataSourceAlias.trim().length() > 0) {
      dsName = dataSourceAlias;
    }
    String objectName = getOfflineTableName(dsName);
    long from = new Date().getTime();
    return LocalDb.saveOfflineObjects(objectName, list).then(getOnFulfilled(dirtyRecords, from, validate))
            .catch_(reason -> getOnError(reason, validate));
  }

}
