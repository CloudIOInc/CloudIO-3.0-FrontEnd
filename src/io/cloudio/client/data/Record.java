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
import java.util.Iterator;

import elemental2.promise.Promise;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import gwt.interop.utils.shared.collections.StringMap.ForEachFn;
import io.cloudio.client.Console;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.SideEffectCallback;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.utils.IOCommonUtils;
import io.cloudio.shared.IOException;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(namespace = JsPackage.GLOBAL, name = "Object")
public class Record {

  public enum Status {
    Delete, Insert, New, Query, Update, Validate;
  }

  private static final Map<Object> EMPTY_MAP = Immutable.Map();

  private static boolean checkFilter(Object value, String filter) {
    if (value == null)
      return false;
    String val = null;
    if (!(value instanceof String)) {
      val = value.toString();
    } else {
      val = (String) value;
    }
    if (val.toLowerCase().indexOf(filter) != -1) {
      return true;
    }
    return false;
  }

  @JsIgnore
  public static Record create(AbstractDataStore store) {
    return create(store, null, false);
  }

  @JsIgnore
  static Record create(AbstractDataStore store, StringMap<Object> o, boolean makeDirty) {
    if (o != null)
      o.remove("_rs");
    Record r = new Record(newUUID(store, o));
    r.store = store;
    r._map = o == null ? EMPTY_MAP : Immutable.Map(o);
    r._origMap = makeDirty ? EMPTY_MAP : r._map;
    r.status = makeDirty ? Status.Insert : Status.New;
    r.originalStatus = Status.New;
    r.localDataMap = EMPTY_MAP;
    return r;
  }

  @JsIgnore
  public static Record fromMap(AbstractDataStore store, Map<Object> o) {
    String uuid = null;
    if (store != null && store.getUuidAttribute() != null) {
      Object uuidObj = o.get(store.getUuidAttribute());
      if (uuidObj != null && !(uuidObj instanceof String)) {
        uuidObj = uuidObj.toString();
      }
      uuid = (String) uuidObj;
    }
    if (uuid == null) {
      uuid = IOReactAPI.getIO().uuid();
    }
    Record r = new Record(uuid);
    r._map = o;
    r._origMap = r._map;
    r.store = store;
    return r;
  }

  public void makeEditable() {
    if (this.o != null) this._map = Immutable.Map(this.o);
  }

  public void makeOrigEditable() {
    if (this.o != null) {
      this._map = Immutable.Map(this.o);
      this._origMap = Immutable.Map(this.o);
    }
  }

  @JsIgnore
  public static Record fromObject(AbstractDataStore store, StringMap<Object> r) {
    if (store != null && !store.plain) {
      return fromMap(store, Immutable.Map(r));
    } else {
      return fromPlainObject(store, r);
    }
  }

  @JsIgnore
  public static Record fromPlainObject(AbstractDataStore store, StringMap<Object> o) {
    String uuid = null;
    if (store != null && store.getUuidAttribute() != null) {
      Object uuidObj = o.get(store.getUuidAttribute());
      if (uuidObj != null && !(uuidObj instanceof String)) {
        uuidObj = uuidObj.toString();
      }
      uuid = (String) uuidObj;
    }
    if (uuid == null) {
      uuid = IOReactAPI.getIO().uuid();
    }
    Record r = new Record(uuid);
    r.o = o;
    r.store = store;
    return r;
  }

  private static String newUUID(AbstractDataStore store, StringMap<Object> o) {
    String uuid = null;
    if (store != null && store.getUuidAttribute() != null && o != null) {
      Object uuidObj = o.get(store.getUuidAttribute());
      if (uuidObj != null && !(uuidObj instanceof String)) {
        uuidObj = uuidObj.toString();
      }
      uuid = (String) uuidObj;
    }
    if (uuid == null) {
      uuid = IOReactAPI.getIO().uuid();
    }
    return uuid;
  }

  public Map<Object> _map;
  private Map<Object> _origMap;
  protected List<Record> children = null;
  HashMap<String, AbstractDataStore> childStores;
  private StringMap<String> errorMessages;
  private StringMap<String> invalidLovMessages;
  private boolean expanded = false;
  private boolean expanding = false;
  private boolean hasMore = false;
  private Record inner = null;
  private Map<Object> localDataMap;
  private StringMap<StringMap<String>> messages;
  public StringMap<Object> o;
  private Status originalStatus = Status.New;
  private boolean paginationPending = false;
  private Record treeNodeParent;
  @JsIgnore
  protected Status status;
  @JsIgnore
  public AbstractDataStore store;
  public final String uuid;
  private Status preValidateStatus;
  private String changedAttribute;
  private int counter = 1;
  private Record transactionParent;
  private HashMap<String, StoreData> childCache;
  private boolean doTrim = true;
  private boolean savePending = false;
  // Flag to skip duplicate error records.(Added for the fix #4428)
  private boolean saveCompleted = false;

  public boolean isSaveCompleted() {
    return saveCompleted;
  }

  public void setSaveCompleted(boolean saveCompleted) {
    this.saveCompleted = saveCompleted;
  }

  public boolean isSavePending() {
    return savePending;
  }

  public void setSavePending(boolean savePending) {
    this.savePending = savePending;
  }

  public void setDoTrim(boolean doTrim) {
    this.doTrim = doTrim;
  }

  protected Record(String uuid) {
    this.uuid = uuid;
  }

  public Promise<Object> addChild(Record child, String isLeafAttr, String parentNodeIdAttr, String nodeIdAttr,
          boolean isMove) {
    Record record = cloneRecord();
    if (record.children == null) {
      record.children = Immutable.List();
      record._map = record._map.set(isLeafAttr, "N");
    }
    double index = record.children.indexOf(child);
    if (index == -1) {
      if (isMove) {
        if (child.treeNodeParent != null) {
          child.treeNodeParent.removeChild(child, isLeafAttr);
        } else {
          if (child.expanded) {
            if (child.store != null && child.store != store) {
              child.store.removeChildren(child);
            } else {
              store.removeChildren(child);
            }
          }
          if (child.store != null && child.store != store) {
            child.store.removeRecord(child);
          } else {
            store.removeRecord(child);
          }
          if (child.store != null && child.store != store) {
            if (child.store.records.size > child.store.getCurrentRecordIndex()) {
              child.store.updateRecordAtIndex(child.store.getCurrentRecordIndex(),
                      child.store.getRecordAt(child.store.getCurrentRecordIndex()));
            }
          }
        }
      }

      this.inner = record;

      final Record clonedChild = child.cloneRecord(store);
      if (isMove) {
        child.inner = clonedChild;
      }
      clonedChild._map = clonedChild._map.set(parentNodeIdAttr, record.get(nodeIdAttr));
      clonedChild.treeNodeParent = record;
      record.children = record.children.insert(0d, clonedChild);
      store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      Promise<Object> promise = null;
      if (!record.isExpanded()) {
        promise = record.expand();
      } else {
        store.insertSingleChildInternal(record, clonedChild, 0d);
        if (clonedChild.expanded) {
          this.store.insertChildrenInternal(clonedChild, clonedChild.children);
        }
        this.store.fire("Store.ExpandCollapse", clonedChild);
      }
      if (promise != null) {
        promise.then(r -> this.store.setCurrentRecord(clonedChild));
      } else {
        promise = this.store.setCurrentRecord(clonedChild);
      }
      return promise;
    }
    return Promise.resolve(this);
  }

  public void addChildren(List<Record> data) {
    data.forEach((r, i) -> {
      r.treeNodeParent = this;
      return true;
    });
    if (this.children == null) {
      this.children = data;
    } else {
      this.children = this.children.concat(data);
    }
  }

  public Record clearAllErrors(boolean mutate) {
    if (hasInner()) {
      return this.inner.clearAllErrors(mutate);
    }
    if (errorMessages != null && errorMessages.size() > 0) {
      Record record = mutate ? this : cloneRecord();
      record.errorMessages.clear();
      if (!mutate) {
        this.inner = record;
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      }
      return record;
    }
    return this;
  }

  public Record clearAllMessages(boolean mutate) {
    if (hasInner()) {
      return this.inner.clearAllMessages(mutate);
    }
    if (messages != null && messages.size() > 0) {
      Record record = mutate ? this : cloneRecord();
      record.messages.clear();
      if (!mutate) {
        this.inner = record;
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      }
      return record;
    }
    return this;
  }

  public Record clearError(String attr, boolean mutate) {
    if (hasInner()) {
      return this.inner.clearError(attr, mutate);
    }
    if (errorMessages != null && errorMessages.hasKey(attr)) {
      Record record = mutate ? this : cloneRecord();
      record.errorMessages.remove(attr);
      if (!mutate) {
        this.inner = record;
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      }
      return record;
    }
    return this;
  }

  public Record clearInner() {
    this.inner = null;
    return this;
  }

  public Record clearMessage(String attr, boolean mutate) {
    if (hasInner()) {
      return this.inner.clearMessage(attr, mutate);
    }
    if (messages != null && messages.get(attr) != null) {
      Record record = mutate ? this : cloneRecord();
      record.messages.remove(attr);
      if (!mutate) {
        this.inner = record;
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      }
      return record;
    }
    return this;
  }

  @JsIgnore
  private Record cloneRecord(AbstractDataStore store) {
    if (hasInner()) {
      throw new IOException("Developer Error", "You are trying to clone a stale record!");
    }
    Record r = new Record(uuid);
    r.counter = this.counter + 1;
    r._map = _map;
    r._origMap = _origMap;
    r.store = store;
    r.errorMessages = errorMessages;
    r.invalidLovMessages = invalidLovMessages;
    r.messages = messages;
    r.status = status;
    r.originalStatus = originalStatus;
    r.preValidateStatus = preValidateStatus;
    r.localDataMap = localDataMap;
    r.o = o;
    r.treeNodeParent = treeNodeParent;
    r.expanded = expanded;
    r.hasMore = hasMore;
    r.paginationPending = paginationPending;
    r.expanding = expanding;
    r.childCache = childCache;
    r.doTrim = doTrim;

    if (children != null) {
      r.children = children.map((c, index) -> {
        // If store is different then deep clone all the children with new store
        // instance.
        if (this.store != store) {
          c = c.cloneRecord(store);
        }
        c.treeNodeParent = r;
        return c;
      });
    }
    if (treeNodeParent != null) {
      treeNodeParent.replaceChild(this, r);
    }
    return r;
  }

  @JsIgnore
  private Record cloneRecord() {
    return cloneRecord(this.store);
  }

  public Record collapse() {
    if (hasInner()) {
      return this.inner.collapse();
    }
    if (expanded) {
      double idx = store.indexOf(this);
      final Record record = cloneRecord();
      this.store.removeChildren(this);
      // #600 Assign the inner after removing the children, otherwise index will
      // get changed and we get error "Invalid record index -1 passed to update
      // record!"
      this.inner = record;
      record.expanded = !expanded;
      store.updateRecordAtIndex(idx, record);
      return record;
    }
    return this;
  }

  @JsIgnore
  public Record commit(Map<Object> o) {
    Map<Object> origMap = null;
    if (hasInner()) {
      Map<Object> chagnedValues = this.getChangedValuesInThis(o);
      o = this.getMap().mergeImmutableMap(chagnedValues);
      if (this._map != null) {
        origMap = this._map.mergeImmutableMap(chagnedValues);
      }
    }

    if (origMap == null) {
      origMap = o;
    }
    return commitInternal(o, origMap);
  }

  @JsIgnore
  private Record commitInternal(Map<Object> o, Map<Object> origMap) {
    if (hasInner()) {
      return this.inner.commitInternal(o, origMap);
    }
    Record r = this.cloneRecord();
    r._map = o;
    if (isValidate()) {
      r.commitValidation();
    } else {
      r._origMap = origMap;
      if (origMap == o) {
        r.setStatus(Record.Status.Query, true);
      }
    }
    this.inner = r;
    return r;
  }

  public Record delete() {
    return this.store.deleteRecord(this.getInner());
  }

  void ensureChildStores() {
    if (hasInner()) {
      this.inner.ensureChildStores();
      return;
    }
    if (childStores == null) {
      childStores = new HashMap<String, AbstractDataStore>();
    }
  }

  private StringMap<String> ensureErrorMessages() {
    if (hasInner()) {
      return this.inner.ensureErrorMessages();
    }
    if (errorMessages == null) {
      errorMessages = JsStringMap.create();
    }
    return errorMessages;
  }

  private StringMap<StringMap<String>> ensureMessages() {
    if (hasInner()) {
      return this.inner.ensureMessages();
    }
    if (messages == null) {
      messages = JsStringMap.create();
    }
    return messages;
  }

  public Promise<Object> expand() {
    if (hasInner()) {
      return this.inner.expand();
    }
    if (!expanded) {
      final Record record = cloneRecord();
      this.inner = record;
      if (record.getChildren() == null) {
        record.expanding = true;
      }
      store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      record.expanded = !expanded;
      if (record.getChildren() == null) {
        return this.store.fetchChildren(record).then(r -> {
          Record rr = record.cloneRecord();
          rr.expanding = false;
          record.inner = rr;
          store.updateRecordAtIndex(store.getRecords().indexOf(record), rr);
          this.store.fire("Store.ExpandCollapse", rr);
          return Promise.resolve(r);
        }).catch_(e -> {
          Record rr = record.cloneRecord();
          rr.expanding = false;
          record.inner = rr;
          store.updateRecordAtIndex(store.getRecords().indexOf(record), rr);
          return IOReactAPI.getIO().handleCatchError(e);
        });
      } else {
        this.store.insertChildrenInternal(record, record.children);
        this.store.fire("Store.ExpandCollapse", record);
      }
      return Promise.resolve(record);
    }
    return Promise.resolve(this);
  }

  public boolean filter(String filter, Array<String> attributes) {
    if (hasInner()) {
      return this.inner.filter(filter, attributes);
    }

    boolean isSearchOnAttribute = attributes != null && attributes.getLength() > 0;
    if (!isSearchOnAttribute && this.status.toString().toLowerCase().indexOf(filter) != -1) {
      return true;
    }

    return _map != null ? _map.find((value, key) -> {
      if (isSearchOnAttribute && attributes.indexOf(key) == -1) {
        return false;
      }
      return this.checkFilter(value, filter);
    }) != null : o.keys().find(key -> {
      if (isSearchOnAttribute && attributes.indexOf(key) == -1) {
        return false;
      }
      return this.checkFilter(o.get(key), filter);
    }) != null;
  }

  public boolean filterlocal(StringMap<Object> filterConfig, String attribute) {
    if (hasInner()) {
      return this.inner.filterlocal(filterConfig, attribute);
    }
    Object value = _map != null ? _map.get(attribute) : o.get(attribute);
    return IOReactAPI.getIO().checkFilterConfig(filterConfig, value);
  }

  public void forceSetAsCurrentRecord() {
    if (hasInner()) {
      this.inner.forceSetAsCurrentRecord();
      return;
    }
    if (isCurrentRecord()) {
      return;
    }
    double index = store.indexOf(this);
    if (index != -1) {
      this.store.forceSetCurrentRecordIndex(index);
    } else {
      throw new IOException("Developer Error",
              "setAsCurrentRecord() is called on an invalid record. This record is not part of the store!");
    }
  }

  public void forEach(SideEffectCallback<Object> sideEffect) {
    if (_map != null) {
      _map.forEach(sideEffect);
    } else if (o != null) {
      o.forEach((v, k, m) -> sideEffect.sideEffect(v, k));
    }
  }

  public <T> T get(String key) {
    if (hasInner()) {
      return this.inner.get(key);
    }
    return this.getInThis(key);
  }

  public JsPlainObj getAsJsPlainObj() {
    return (JsPlainObj) toJS();
  }

  @JsProperty(name = "children")
  public List<Record> getChildren() {
    return children;
  }

  public AbstractDataStore getChildStore(String embededParentAttribute) {
    if (hasInner()) {
      return this.inner.getChildStore(embededParentAttribute);
    }
    return childStores == null ? null : childStores.get(embededParentAttribute);
  }

  public Object getData(String key) {
    if (hasInner()) {
      return this.inner.getData(key);
    }
    return this.getDataInThis(key);
  }

  private <T> T getDataInThis(String key) {
    if (localDataMap != null) {
      return (T) localDataMap.get(key);
    } else {
      return null;
    }
  }

  public Double getDouble(String key) {
    if (hasInner()) {
      return this.inner.getDouble(key);
    }
    Object o = get(key);
    if (o == null) {
      return null;
    } else if (o instanceof Double) {
      return (Double) o;
    } else if (o instanceof Number) {
      return new Double(((Number) o).doubleValue());
    } else {
      try {
        return new Double(o.toString());
      } catch (NumberFormatException e) {
        return null;
      }
    }
  }

  public String getError(String attr) {
    String invalidLovMsg = getLovInvalid(attr);
    if (invalidLovMsg != null) {
      return invalidLovMsg;
    }
    if (hasInner()) {
      return this.inner.getError(attr);
    }
    if (errorMessages == null)
      return null;
    return errorMessages.get(attr);
  }

  public StringMap<String> getErrors() {
    return errorMessages;
  }

  public Record getInner() {
    if (this.inner != null) {
      return inner.getInner();
    }
    return this;
  }

  private <T> T getInThis(String key) {
    Object val = null;
    if (_map != null) {
      val = _map.get(key);
    } else if (o != null) {
      val = o.get(key);
    } else {
      val = null;
    }
    if (val == null) {
      val = this.getData(key);
    }
    return (T) val;
  }

  public Record getLastChildRecordRecursive() {
    if (hasInner()) {
      return this.inner.getLastChildRecordRecursive();
    }
    if (children != null && children.size > 0 && expanded) {
      Record last = children.last();
      return last.getLastChildRecordRecursive();
    }
    return this;
  }

  @JsProperty(name = "level")
  public int getLevel() {
    if (hasInner()) {
      return this.inner.getLevel();
    }
    int level = 0;
    Record parent = this.getTreeNodeParent();
    while (parent != null) {
      parent = parent.getTreeNodeParent();
      level++;
    }
    return level;
  }

  @JsProperty(name = "levels")
  public Array<String> getLevels() {
    if (hasInner()) {
      return this.inner.getLevels();
    }
    Array<String> array = JsArray.create();
    double index;
    Record parent = this.getTreeNodeParent();
    Record $this = this;
    while (parent != null) {
      index = parent.children.indexOf($this);
      if (index == parent.children.size - 1) {
        array.push(this == $this ? "L" : "H");
      } else if (index == 0) {
        array.push(this == $this ? "F" : "P");
      } else {
        array.push(this == $this ? "M" : "P");
      }
      $this = parent;
      parent = parent.getTreeNodeParent();
    }
    return array.reverse();
  }

  public Map<Object> getMap() {
    if (hasInner()) {
      return this.inner.getMap();
    }
    return _map;
  }

  public String getMessage(String attr) {
    if (hasInner()) {
      return this.inner.getMessage(attr);
    }
    if (messages != null && messages.get(attr) != null)
      return messages.get(attr).get("message");
    return null;
  }

  public String getMessageType(String attr) {
    if (hasInner()) {
      return this.inner.getMessageType(attr);
    }
    if (messages != null && messages.get(attr) != null)
      return messages.get(attr).get("type");
    return null;
  }

  @JsProperty(name = "treeNodeParent")
  public Record getTreeNodeParent() {
    if (hasInner()) {
      return this.inner.getTreeNodeParent();
    }
    return treeNodeParent;
  }

  public void setTreeNodeParent(Record parent) {
    this.treeNodeParent = parent;
  }

  public String getStatus() {
    if (hasInner()) {
      return this.inner.getStatus();
    }
    return status == null ? Status.New.toString() : status.toString();
  }

  public String getStatusChar() {
    if (hasInner()) {
      return this.inner.getStatusChar();
    }
    return status.toString().substring(0, 1);
  }

  @JsProperty(name = "store")
  public AbstractDataStore getStore() {
    return store;
  }

  public String getString(String key) {
    if (hasInner()) {
      return this.inner.getString(key);
    }
    Object o = get(key);
    if (o == null)
      return null;
    else if (o instanceof String)
      return (String) o;
    else
      return o.toString();
  }

  public boolean hasChanged(String attr) {
    if (attr == null)
      return hasInner();
    return hasInner() && !IOCommonUtils.isEqual(getInThis(attr), this.inner.get(attr));
  }

  public boolean hasError(String attr) {
    return this.getError(attr) != null;
  }

  public boolean hasErrors() {
    StringMap<String> errors = this.getErrors();
    if (errors != null) {
      return errors.keys().getLength() > 0;
    }
    return false;
  }

  public boolean hasInner() {
    return this.inner != null;
  }

  public boolean isCurrentRecord() {
    if (hasInner()) {
      return this.inner.isCurrentRecord();
    }
    if (this.store != null) {
      return this.store.getCurrentRecord() == this;
    }
    return false;
  }

  public boolean isDelete() {
    if (hasInner()) {
      return this.inner.isDelete();
    }
    return this.status == Status.Delete;
  }

  @JsIgnore
  public boolean isDirty() {
    if (hasInner()) {
      return this.inner.isDirty();
    }
    return (_map != null && _map != _origMap);
  }

  public boolean isDirty(String attr) {
    if (hasInner()) {
      return this.inner.isDirty(attr);
    }
    boolean recordDirty = isDirty();
    if (attr == null) {
      return recordDirty;
    }
    if (recordDirty) {
      return !IOCommonUtils.isEqual(_map.get(attr), _origMap.get(attr));
    }
    return false;
  }

  public Object getOriginalValue(String attr) {
    return _origMap != null ? _origMap.get(attr) : null;
  }

  public boolean isEqual(Record r) {
    return r != null && this.getInner() == r.getInner();
  }

  @JsProperty(name = "expanded")
  public boolean isExpanded() {
    return expanded;
  }

  @JsProperty(name = "expanding")
  public boolean isExpanding() {
    return expanding;
  }

  public boolean isFromDB() {
    if (hasInner()) {
      return this.inner.isFromDB();
    }
    return this.status != Status.New && status != Status.Insert;
  }

  @JsProperty(name = "hasMore")
  public boolean isHasMore() {
    return hasMore;
  }

  @JsProperty(name = "doTrim")
  public boolean doTrim() {
    return doTrim;
  }

  public boolean isInsert() {
    if (hasInner()) {
      return this.inner.isInsert();
    }
    return this.status == Status.Insert;
  }

  public boolean isPaginationPending() {
    return paginationPending;
  }

  public boolean isUpdate() {
    if (hasInner()) {
      return this.inner.isUpdate();
    }
    return this.status == Status.Update;
  }

  public boolean isValidate() {
    if (hasInner()) {
      return this.inner.isValidate();
    }
    return this.status == Status.Validate;
  }

  public boolean isValid() {
    if (hasInner()) {
      return this.inner.isValid();
    }
    if ((errorMessages != null && errorMessages.keys().getLength() > 0)
            || invalidLovMessages != null && invalidLovMessages.keys().getLength() > 0) {
      return false;
    }
    return true;
  }

  public Record merge(StringMap<Object> map) {
    if (hasInner()) {
      return this.inner.merge(map);
    }
    if (store == null) {
      throw new IOException("Setup Issue", "Record cannot be updated in a JSON store");
    }
    if (_map == null) {
      throw new IOException("Setup Issue",
              "Record cannot be updated in a plain store " + store.getDataSourceAlias());
    }
    Record record = cloneRecord();
    if (record.status == Status.New) {
      record.status = Status.Insert;
    } else if (record.status == Status.Query) {
      record.status = Status.Update;
    }
    record._map = record._map.mergeMap(map);
    map.forEach(new ForEachFn<Object>() {
      @Override
      public void forEach(Object value, String key, StringMap<Object> map) {
        record.clearError(key, true);
      }
    });
    this.inner = record;
    store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
    return record;
  }

  @JsMethod
  public Promise<Object> next() {
    if (!this.hasMore || this.paginationPending) {
      return Promise.reject(false);
    }
    this.paginationPending = true;
    return this.store.fetchChildren(this).then(r -> {
      this.paginationPending = false;
      return Promise.resolve(r);
    }).catch_(err -> {
      this.paginationPending = false;
      return Promise.reject(err);
    });
  }

  @JsIgnore
  Record prepareForDelete() {
    if (hasInner()) {
      return this.inner.prepareForDelete();
    }
    if (store == null) {
      throw new IOException("Setup Issue", "Record cannot be deleted in a JSON store");
    }
    if (_map == null) {
      throw new IOException("Setup Issue",
              "Record cannot be deleted in a plain store " + this.store.getDataSourceAlias());
    }
    Record record = cloneRecord();
    record._map = record._map.set("_rs", "D");
    record.status = Status.Delete;
    this.inner = record;
    return record;
  }

  public Record removeChild(Record child, String isLeafAttr) {
    if (children != null) {
      double index = children.indexOf(child);
      if (index != -1) {
        Record record = cloneRecord();
        record.children = record.children.delete(index);
        if (record.children.size == 0) {
          record.children = null;
          record.expanded = false;
          record._map = record._map.set(isLeafAttr, "Y");
        }
        child.treeNodeParent = null;
        this.inner = record;
        if (child.expanded) {
          store.removeChildren(child);
        }
        store.removeRecord(child);
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
        return record;
      }
    }
    return this;
  }

  private void replaceChild(Record record, Record r) {
    if (this.children != null) {
      this.children = this.children.set(this.children.indexOf(record), r);
    }

  }

  public Record reset() {
    if (hasInner()) {
      return this.inner.reset();
    }
    Record record = this;
    if (record._origMap != null) {
      record = cloneRecord();
      record._map = record._origMap;
      record.status = record.originalStatus;
      this.inner = record;
      store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
    }
    return record;
  }

  public Record set(String key, Object value) {
    if (hasInner()) {
      return this.inner.set(key, value);
    }
    if (store == null) {
      throw new IOException("Setup Issue", "Record cannot be updated in a JSON store");
    }
    if (_map == null) {
      throw new IOException("Setup Issue",
              "Record cannot be updated in a plain store " + store.getDataSourceAlias());
    }
    double index = store.getRecords().indexOf(this);
    if (index == -1) {
      Console.error("record: [" + uuid + "] is not part of the store!");
    }
    if (value instanceof String && this.doTrim) {
      value = ((String) value).trim();
    }
    if ("".equals(value)) {
      value = null;
    }
    Object oldValue = this.get(key);
    if (IOCommonUtils.isEqual(oldValue, value)) {
      return this;
    }
    Record record = cloneRecord();
    if (record.status == Status.New) {
      record.originalStatus = Status.New;
      record.status = Status.Insert;
    } else if (record.status == Status.Query) {
      record.originalStatus = Status.Query;
      record.status = Status.Update;
    }
    record._map = record._map.set(key, value);
    record.clearError(key, true);
    record.clearMessage(key, true);
    this.inner = record;
    JsPlainObj props = JsPlainObj.$jsPlainObj("viewAttribute", key, "oldValue", oldValue, "newValue", value);
    store.fire("Record.AttributeChange", props);
    store.updateRecordAtIndex(index, record);
    return record;
  }

  public Promise<Object> setAsCurrentRecord() {
    if (hasInner()) {
      return this.inner.setAsCurrentRecord();
    }
    return this.store != null ? this.store.setCurrentRecord(this) : Promise.resolve(false);
  }

  public void setChildStore(String embededParentAttribute, AbstractDataStore store) {
    if (hasInner()) {
      this.inner.setChildStore(embededParentAttribute, store);
      return;
    }
    ensureChildStores();
    childStores.put(embededParentAttribute, store);
  }

  public Record setData(String key, Object value) {
    if (hasInner()) {
      return this.inner.setData(key, value);
    }
    if (value instanceof String) {
      value = ((String) value).trim();
    }
    if ("".equals(value)) {
      value = null;
    }
    if (IOCommonUtils.isEqual(this.getData(key), value)) {
      return this;
    }
    if (localDataMap == null) {
      localDataMap = EMPTY_MAP;
    }
    Record record = cloneRecord();
    record.localDataMap = value == null ? record.localDataMap.delete(key) : record.localDataMap.set(key, value);
    this.inner = record;
    store.updateDataRecordAtIndex(store.getRecords().indexOf(this), record);
    return record;
  }

  public Record setError(String attr, String message) {
    if (hasInner()) {
      return this.inner.setError(attr, message);
    }
    Record record = cloneRecord();
    record.ensureErrorMessages().put(attr, message);
    this.inner = record;
    store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
    return record;
  }

  public void setExpanded(boolean expanded) {
    this.expanded = expanded;
  }

  public void setHasMore(boolean hasMore) {
    this.hasMore = hasMore;
  }

  public Record setMessage(String attr, String message, String type) {
    if (hasInner()) {
      return this.inner.setMessage(attr, message, type);
    }
    Record record = cloneRecord();

    StringMap<String> value = JsStringMap.create();
    value.put("message", message);
    value.put("type", type);
    record.ensureMessages().put(attr, value);

    this.inner = record;
    store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
    return record;
  }

  @JsProperty(name = "status")
  public String status() {
    return getStatus();
  }

  public Promise<Object> toggleExpand() {
    if (hasInner()) {
      return this.inner.toggleExpand();
    }
    if (expanded) {
      Record record = collapse();
      this.store.fire("Store.ExpandCollapse", record);
      return Promise.resolve(record);
    } else {
      return this.expand();
    }
  }

  public StringMap<Object> toJS() {
    if (hasInner()) {
      return this.inner.toJS();
    }
    StringMap<Object> js = _map != null ? _map.toJS() : o;
    JsHelper.setObjectProperty(js, "_rs", getStatusChar());
    StringMap<Object> params = JsHelper.createObject();
    params.put("va", changedAttribute);
    params.put("va.ov", getOriginalValue(changedAttribute));
    JsHelper.setObjectProperty(js, "_params", params);
    return js;
  }

  @JsIgnore
  public void setStatus(Status status) {
    setStatus(status, false);
  }

  public Record prepareForValidation(String changedAttribute) {
    if (hasInner()) {
      return this.inner.prepareForValidation(changedAttribute);
    }
    if (this.status != Status.Validate) {
      this.preValidateStatus = this.status;
    }
    this.changedAttribute = changedAttribute;
    setStatus(Status.Validate, false);
    return this;
  }

  private Record commitValidation() {
    if (hasInner()) {
      throw new IOException("Developer Error",
              "Error in call to commitValidation. Record has inner! [" + this.uuid + "]");
    }
    this.status = this.preValidateStatus;
    this.preValidateStatus = null;
    this.changedAttribute = null;
    return this;
  }

  @JsIgnore
  public void setStatus(Status status, boolean force) {
    if (hasInner()) {
      this.inner.setStatus(status, force);
      return;
    }
    if (originalStatus == null || force) {
      originalStatus = status;
    }
    this.status = status;
  }

  public void putChildCache(String dsAlias, StoreData storeData) {
    if (hasInner()) {
      this.inner.putChildCache(dsAlias, storeData);
    }
    this.ensureChildCache();
    this.childCache.put(dsAlias, storeData);
  }

  public StoreData getChildCache(String dsAlias) {
    if (hasInner()) {
      return this.inner.getChildCache(dsAlias);
    }
    return this.childCache != null ? this.childCache.get(dsAlias) : null;
  }

  void ensureChildCache() {
    if (hasInner()) {
      this.inner.ensureChildStores();
    }
    if (childCache == null) {
      childCache = new HashMap<String, StoreData>();
    }
  }

  public Record getTransactionParent() {
    return transactionParent;
  }

  public void setTransactionParent(Record transactionParent) {
    this.transactionParent = transactionParent;
  }

  public boolean hasDirtyCachedChildren() {
    if (this.childCache == null) {
      return false;
    }

    Iterator<String> it = this.childCache.keySet().iterator();
    while (it.hasNext()) {
      String key = it.next();
      StoreData storeData = this.childCache.get(key);
      if (storeData != null) {
        if (storeData.deletedRecords != null && storeData.deletedRecords.size > 0) {
          return true;
        }
        Record foundDirty = storeData.records.find((rec, j) -> {
          return rec.isDirty() || rec.hasDirtyCachedChildren();
        });
        if (foundDirty != null) {
          return true;
        }
      }
    }

    return false;
  }

  @JsIgnore
  private Map<Object> getChangedValuesInThis(Map<Object> o) {
    if (o == null) {
      return o;
    }
    Array<String> keys = o.toJS().keys();

    final StringMap<Object> changedValues = keys.reduce((acc, attr) -> {
      if (!IOCommonUtils.isEqual(o.get(attr), this.getInThis(attr))) {
        acc.put(attr, o.get(attr));
      }
      return acc;
    }, JsStringMap.create());

    if (this._map != null) {
      // deleted attributes
      Array<String> deletedAttributes = this._map.toJS().keys().filter(key -> keys.indexOf(key) == -1);
      deletedAttributes.forEachElem(key -> {
        changedValues.put(key, null);
      });
    }
    return Immutable.Map(changedValues);
  }

  public String getLovInvalid(String attr) {
    if (hasInner()) {
      return this.inner.getLovInvalid(attr);
    }
    if (invalidLovMessages == null)
      return null;
    return invalidLovMessages.get(attr);
  }

  private StringMap<String> ensureinvalidLovMessages() {
    if (hasInner()) {
      return this.inner.ensureinvalidLovMessages();
    }
    if (invalidLovMessages == null) {
      invalidLovMessages = JsStringMap.create();
    }
    return invalidLovMessages;
  }

  public Record makeLovInvalid(String attr, String message) {
    if (hasInner()) {
      return this.inner.makeLovInvalid(attr, message);
    }
    Record record = cloneRecord();
    record.ensureinvalidLovMessages().put(attr, message);
    this.inner = record;
    store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
    return record;
  }

  public Record clearLovInvalid(String attr, boolean mutate) {
    if (hasInner()) {
      return this.inner.clearLovInvalid(attr, mutate);
    }
    if (invalidLovMessages != null && invalidLovMessages.hasKey(attr)) {
      Record record = mutate ? this : cloneRecord();
      record.invalidLovMessages.remove(attr);
      if (!mutate) {
        this.inner = record;
        store.updateRecordAtIndex(store.getRecords().indexOf(this), record);
      }
      return record;
    }
    return this;
  }

}
