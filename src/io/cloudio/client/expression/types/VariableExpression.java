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

package io.cloudio.client.expression.types;

import io.cloudio.client.expression.ExpressionEngine;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Tokenizer;

public class VariableExpression extends Expression {
  String variable;

  public VariableExpression(String expression, Tokenizer.Token token, String variable) {
    super(expression, token);
    this.variable = variable;
  }

  @Override
  public Object eval(IContext context) {
    return ExpressionEngine.getVariable(variable);
  }

  @Override
  public String toString() {
    return variable;
  }
}