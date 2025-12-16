
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.Console;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class ClientLog extends Function<Object, Boolean> {

  public ClientLog(String name) {
    super(name, 1, 20);
  }

  @Override
  public Boolean eval(List<Object> parameters, IContext context) {
    Console.log(parameters.toArray());
    return Boolean.TRUE;
  }

}
