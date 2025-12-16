
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.metadata.Platform;

public class ClientFormatPrettyDate extends Function<String, String> {

  public ClientFormatPrettyDate() {
    super("formatPrettyDate", 1, 2);
  }

  @Override
  public String eval(List<String> parameters, IContext context) {
    String date = parameters.get(0);
    if (date == null || date.trim() == "") {
      return null;
    }
    if (parameters.size() > 1) {
      return Platform.get().getPrettyDate(date, parameters.get(1));
    }
    return Platform.get().getPrettyDate(date, null);
  }

}
