package io.cloudio.client.expression.functions;

import java.util.List;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Util;
import io.cloudio.client.metadata.Platform;

public class ClientToDate extends Function<Object, String> {

  public ClientToDate()  {
    super("stringToDate", 2, 3);
  }

  @Override
  public String eval(List<Object> parameters, IContext context) {
    String date = Util.getStringValue(parameters.get(0));
    String format = Util.getStringValue(parameters.get(1));
    Boolean isStringDate2 = false;
    if (parameters.size() > 2) {
      isStringDate2 = Util.getBooleanValue(parameters.get(2));
    }
    return Platform.get().stringToDate(date, format, isStringDate2.booleanValue());
  }
  
}
