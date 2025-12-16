
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Util;

public class ToNumber extends Function<Object, Double> {

  public ToNumber() {
    super("toNumber", 1, 1);
  }

  @Override
  public Double eval(List<Object> parameters, IContext context) {
    String val = Util.getStringValue(parameters.get(0));
    if (val != null && val.trim().length() > 0) {
      return Double.parseDouble(val);
    }
    return null;
  }

}
