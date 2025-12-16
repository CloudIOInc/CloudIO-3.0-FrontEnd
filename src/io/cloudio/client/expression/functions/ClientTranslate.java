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

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.metadata.IOReactAPI;

public class ClientTranslate extends Function<String, String> {
  public ClientTranslate() {
    super("translate", 1, 1);
  }

  @Override
  public String eval(List<String> parameters, IContext context) {
    String result = null;
    if (parameters.size() > 0) {
      result = IOReactAPI.getIO().translateAction((String) parameters.get(0));
    }
    return result;
  }
}
