
package io.cloudio.client.data;

import jsinterop.annotations.JsType;

@JsType(isNative = true)
public class Lodash {

  public native String camelCase(String value);

  public native String kebabCase(String value);

  public native String lowerCase(String value);

  public native String snakeCase(String value);

  public native String startCase(String value);

  public native String upperCase(String value);

}
