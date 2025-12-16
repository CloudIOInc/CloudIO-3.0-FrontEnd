/*
 * Copyright (c) 2014 - present CloudIO Inc.
 * 440 N. Wolfe Rd., Sunnyvale, CA 94085
 * All rights reserved.
 *
 * This software is the confidential and proprietary information of
 * CloudIO Inc. ("Confidential Information").  You shall not disclose
 * such Confidential Information and shall use it only in accordance
 * with the terms of the license agreement you entered into with CloudIO.
 */

package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class EvalXFunction extends Function<String, Object> {

  public EvalXFunction() {
    super("evalX", 1, 1);
  }

  @Override
  public Object eval(List<String> parameters, IContext context) {
    if (parameters.size() > 0) {
      PlatformContext platform = context.getPlatformContext();
      String exp = parameters.get(0);
      return platform.evalWithContextAndExceptionHandling(exp, context);
    }
    return null;
  }
}
