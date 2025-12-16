
package io.cloudio.client.expression.functions;

import java.util.Arrays;
import java.util.List;

import io.cloudio.client.expression.ExpressionEngine;
import io.cloudio.client.expression.ExpressionException;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class VarFunction extends Function<Object, Object> {

  public VarFunction() {
    super("var", 1, 2);
  }

  @Override
  public Object eval(List<Object> parameters, IContext context) {
    if (parameters.get(0) instanceof String) {
      Object defaultValue = null;
      if (parameters.size() == 2) {
        defaultValue = parameters.get(1);
      }
      ExpressionEngine.addVariable((String) parameters.get(0), defaultValue);
      return defaultValue;
    } else {
      throw new ExpressionException(
              "Invalid parameters passed to VAR " + Arrays.toString(parameters.toArray()));
    }
  }

}
