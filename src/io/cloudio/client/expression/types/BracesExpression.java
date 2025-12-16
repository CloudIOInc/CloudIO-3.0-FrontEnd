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

import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Tokenizer;

public class BracesExpression extends Expression {
  String value;

  public BracesExpression(String expression, Tokenizer.Token token, String value) {
    super(expression, token);
    this.value = value;
  }

  @Override
  public String eval(IContext context) {
    return value;
  }

  public String value() {
    return value;
  }

  @Override
  public String toString() {
    return value.toString();
  }
}