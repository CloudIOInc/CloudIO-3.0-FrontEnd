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

package io.cloudio.client.expression;

import java.util.List;

import io.cloudio.client.expression.types.Expression;

public abstract class DeferredFunction extends Function<Expression, Expression> {

  public DeferredFunction(String name, int minParams, int maxParams) {
    super(name, minParams, maxParams);
  }

  public DeferredFunction(String name, int numParams) {
    this(name, numParams, numParams);
  }

  public abstract Expression eval(List<Expression> parameters, IContext context);

}