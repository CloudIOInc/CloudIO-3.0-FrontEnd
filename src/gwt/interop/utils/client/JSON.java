
package gwt.interop.utils.client;

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL)
public class JSON {
  public static native <T> String stringify(Object o, JsonStringifyCallback<T> callback, int n);

  public static native <O> O parse(String json);
}
