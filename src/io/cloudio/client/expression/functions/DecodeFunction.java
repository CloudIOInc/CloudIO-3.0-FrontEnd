
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Util;

public class DecodeFunction extends Function<Object, Object> {

  public DecodeFunction() {
    super("decode", 3, 200);
  }

  @Override
  public Object eval(List<Object> parameters, IContext context) {
    Object p1 = parameters.get(0);
    int len = parameters.size();
    Object result = null;
    for (int i = 1; i < len; i += 2) {
      if (len == i + 1) {
        result = parameters.get(i);
      } else {
        if (Util.equals(p1, parameters.get(i))) {
          result = parameters.get(i + 1);
          break;
        }
      }
    }
    if (result == null) {
      if (len % 2 == 0)
        result = parameters.get(len - 1);
      else
        result = null;
    }
    return result;
  }

}
