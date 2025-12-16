package io.cloudio.client.utils;

import elemental2.promise.Promise;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "iogwt.react")
public class PopupUtility {

  public native static <V> Promise<V> simpleConfirmPopup(String message);
}
