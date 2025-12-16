
package io.cloudio.client.data;

import java.util.List;
import elemental2.promise.Promise;
import io.cloudio.client.metadata.EventBus;
import io.cloudio.client.metadata.EventBusIface;
import io.cloudio.client.metadata.EventHandler;
import io.cloudio.client.metadata.IOReactAPI;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public abstract class BaseDataStore extends StoreData implements EventBusIface {
  protected EventBus eventBus = new EventBus();

  int queryCounter;

  @Override
  public void addListener(String event, EventHandler<Object> listener) {
    eventBus.addListener(event, listener);
  }

  @Override
  public void addListeners(EventHandler<Object> listener, String... events) {
    eventBus.addListeners(listener, events);
  }

  @Override
  public void destroy() {
    eventBus.destroy();
  }

  @Override
  public void clearAllListeners(String event) {
    eventBus.clearAllListeners(event);
  }

  @Override
  public void fire(String event, Object source) {
    eventBus.fire(event, source);
  }

  @Override
  public Promise<Boolean> fireAndWait(String event, Object source) {
    return eventBus.fireAndWait(event, source);
  }

  @Override
  public Promise<Object> fireAndCollect(String event, Object source) {
    return eventBus.fireAndCollect(event, source);
  }

  @Override
  public void removeListener(String event, EventHandler<Object> eventHandler) {
    eventBus.removeListener(event, eventHandler);
  }

  @Override
  public void removeListeners(EventHandler<Object> eventHandler, String... events) {
    eventBus.removeListeners(eventHandler, events);
  }

  public abstract void resetCurrentQueryHash(boolean clearCache);

  abstract void resetCurrentRecordAfterQuery();

  // This is called from Transaction.js
  public StoreData unloadStore() {
    StoreData newStoreData = new StoreData();
    newStoreData.data = this.data;
    newStoreData.deletedRecords = this.deletedRecords;
    newStoreData.orignialRecords = this.orignialRecords;
    newStoreData.paged = this.paged;
    newStoreData.paginationPending = this.paginationPending;
    newStoreData.hasMore = this.hasMore;
    newStoreData.records = this.records;
    newStoreData.remoteQuickFilter = this.remoteQuickFilter;
    newStoreData.sortColumn = this.sortColumn;
    newStoreData.sortOrder = this.sortOrder;
    newStoreData.totalLength = this.totalLength;
    newStoreData.lastQueriedTransactionParentRecord = this.lastQueriedTransactionParentRecord;
    if (this.request != null) {
      newStoreData.request = IOReactAPI.getIO().cloneRestAPIRequest(this.request);
    }
    // TODO: Need to give support for header filter and Search filter config.
    newStoreData.ioSearchFilterConfigs = this.ioSearchFilterConfigs;
    return newStoreData;
  }

  // This is called from Transaction.js
  public void loadStore(StoreData item) {
    if (item == null) {
      return;
    }
    // TODO: Need to give support for header filter and Search filter config.
    this.data = item.data;
    this.deletedRecords = item.deletedRecords;
    this.orignialRecords = item.orignialRecords;
    this.paged = item.paged;
    this.paginationPending = item.paginationPending;
    this.hasMore = item.hasMore;
    this.records = item.records;
    this.remoteQuickFilter = item.remoteQuickFilter;
    this.sortColumn = item.sortColumn;
    this.sortOrder = item.sortOrder;
    this.totalLength = item.totalLength;
    this.request = item.request;
    this.lastQueriedTransactionParentRecord = item.lastQueriedTransactionParentRecord;
    // TODO: Need to give support for header filter and Search filter config.
    this.ioSearchFilterConfigs = item.ioSearchFilterConfigs;

    resetCurrentQueryHash(false);
    // Resetting current query counter so that if any other query is running for
    // different parent then it will get ignore.
    // Later, We will use that query result and cache the data so that it won't
    // fire query again.
    queryCounter = 0;
    resetCurrentRecordAfterQuery();
    fire("Store.AfterQuery", this.records);
  }

  protected void callWhenFree(Object json) {
    List<EventHandler<Object>> callBack = eventBus.getHandlers().get("Store.busyCallBack");
    if (callBack != null && callBack.size() > 0) {
      fire("Store.busyCallBack", json);
    }
  }

}
