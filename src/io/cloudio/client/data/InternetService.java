package io.cloudio.client.data;

import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "iogwt.react")
public class InternetService {
  
  public native static boolean isOnlineMode();
  public native static boolean isOfflineMode();
  

}
