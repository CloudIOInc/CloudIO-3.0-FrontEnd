
package io.cloudio.client.expression.functions;

import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.NoParamFunction;
import io.cloudio.client.metadata.IOReactAPI;

public class Sysdate extends NoParamFunction<String> {

  public Sysdate() {
    super("sysdate");
  }

  @Override
  public String eval(IContext context) {
    return IOReactAPI.getIO().getSysDate();
  }

}
