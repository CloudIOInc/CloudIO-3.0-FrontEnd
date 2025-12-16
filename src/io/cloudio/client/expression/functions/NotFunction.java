
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class NotFunction extends Function<Boolean, Boolean> {

  public NotFunction() {
    super("not", 1, 1);
  }

  @Override
  public Boolean eval(List<Boolean> parameters, IContext context) {
    return !parameters.get(0);
  }

}
