
package io.cloudio.client.context;

import jsinterop.annotations.JsType;

@JsType(namespace = "iocontext")
public class ExpressionOutput {
  public String outputType;
  public String errorMessage;
  public String outputValue;
  public Object outputObject;
}
