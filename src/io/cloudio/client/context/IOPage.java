
package io.cloudio.client.context;

import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.data.Record;
import io.cloudio.client.immutablejs.Map;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL)
public class IOPage {

  @JsProperty(name = "md")
  public native StringMap<Object> md();

  @JsProperty(name = "record")
  public native StringMap<Object> record();

  @JsProperty(name = "controller")
  public native Map<Object> controller();

}
