
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class NvlFunction extends Function<Object, Object> {

  public NvlFunction(String name) {
    super(name, 2, 2);
  }

  @Override
  public Object eval(List<Object> parameters, IContext context) {
    if (parameters.get(0) == null) {
      return parameters.get(1);
    } else {
      return parameters.get(0);
    }
  }

}
