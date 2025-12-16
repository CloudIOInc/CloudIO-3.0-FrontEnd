
package io.cloudio.client.data;

import jsinterop.annotations.JsType;

@JsType(isNative = true)
public class Moment {

  public native String fromNow();

  public native String toISOString();

  public native String format(String pattern);

}
