
package io.cloudio.client.utils;

import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "iogwt.react")
public class TwilUtils {

  public native static TwilUtils getInstance(Object props, Double orgId, String url, String receiver, String twilNumber,
          String datasourceAlias);

}
