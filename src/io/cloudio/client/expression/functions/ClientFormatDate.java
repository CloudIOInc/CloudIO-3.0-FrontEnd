
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class ClientFormatDate extends Function<String, String> {

  public ClientFormatDate() {
    super("formatDate", 1, 2);
  }

  @Override
  public String eval(List<String> parameters, IContext context) {
    Object d = parameters.get(0);
    String format = null;
    if (parameters.size() > 1) {
      format = parameters.get(1);
    }
    return context.formateDate(d, format);
  }

}
