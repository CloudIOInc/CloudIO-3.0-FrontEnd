
package io.cloudio.client.data;

import elemental2.promise.Promise;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "iogwt.react")
public class LocalDb {

  public native static LocalDb getInstance(String dbName, int dbVersion, Object objects, boolean enableLog);

  public native Promise<String> openConnection(boolean createObjects);

  public native Promise<Object> query(String tableName, Array<Object> filterConfigs, JsPlainObj requestData);
  
  public native static Promise<Array<StringMap<Object>>> queryOfflineObject(String tableName, Array<StringMap<Object>> filterConfigs, JsPlainObj requestData, String orderBy);
  
  public native void close();
  
  public native static void updateMetaData();
  
  public native static  Promise<Array<StringMap<Object>>> saveOfflineObjects(String objectId, Array<StringMap<Object>> data);
  
  public native static Promise<Object> increaseLocalDirtyCount();
  
}
