
package io.cloudio.client.data;

import elemental2.promise.Promise;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.shared.IOException;

public class ReadonlyRecord extends Record {

  protected ReadonlyRecord(String uuid) {
    super(uuid);
  }

  public static ReadonlyRecord create(StringMap<Object> map, AbstractDataStore store) {
    String uuid = IOReactAPI.getIO().uuid();
    ReadonlyRecord r = new ReadonlyRecord(uuid);
    r.o = map;
    r.store = store;
    return r;
  }

  @Override
  public <T> T get(String key) {
    if (this.o != null) {
      return (T) this.o.get(key);
    }
    return null;
  }

  @Override
  public Double getDouble(String key) {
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

  @Override
  public String getString(String key) {
    Object o = get(key);
    if (o == null)
      return null;
    else if (o instanceof String)
      return (String) o;
    else
      return o.toString();
  }

  @Override
  public Record set(String key, Object value) {
    throw new IOException("Readonly Record", "You can not set the value on readonly record");
  }

  @Override
  public Record setError(String attr, String message) {
    throw new IOException("Readonly Record", "You can not set the error on readonly record");
  }

  @Override
  public Record delete() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public void forceSetAsCurrentRecord() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Record clearAllErrors(boolean mutate) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Record clearError(String attr, boolean mutate) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public AbstractDataStore getChildStore(String embededParentAttribute) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Object getData(String key) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public StringMap<String> getErrors() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public String getError(String attr) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public String getStatus() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public boolean hasChanged(String attr) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public boolean hasError(String attr) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Record merge(StringMap<Object> map) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Record reset() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Promise<Object> setAsCurrentRecord() {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public Record setData(String key, Object value) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

  @Override
  public void setChildStore(String embededParentAttribute, AbstractDataStore store) {
    throw new IOException("Readonly Record", "You are not allowed to perform this operation!!");
  }

}