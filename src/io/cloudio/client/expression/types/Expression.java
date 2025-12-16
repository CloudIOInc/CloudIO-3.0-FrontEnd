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

import elemental2.dom.DomGlobal;
import io.cloudio.client.expression.ExpressionException;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Tokenizer;

public abstract class Expression {
  Tokenizer.Token token;
  String expression;

  public Tokenizer.Token getToken() {
    return token;
  }

  public void setToken(Tokenizer.Token token) {
    this.token = token;
  }

  public String getExpression() {
    return expression;
  }

  public void setExpression(String expression) {
    this.expression = expression;
  }

  public Expression(String expression, Tokenizer.Token token) {
    this.expression = expression;
    this.token = token;
  }

  public abstract Object eval(IContext context);

  public abstract String toString();

  public Object resolveExpression(Object obj, IContext context) {
    if (!context.isRunning()) {
      return null;
    }
    Object result = obj;
    if (obj instanceof Expression) {
      result = resolveExpression(((Expression) obj).eval(context), context);
    }
    return result;
  }

  ExpressionException resolveError(Throwable t) {
    if (t instanceof ExpressionException) {
      return (ExpressionException) t;
    } else {
      DomGlobal.console.error(t);
      return new ExpressionException(t.getClass().getSimpleName() + " [" + t.getMessage() + "] while invoking "
              + toString()
              + " at character position " + token.getPos() + " in expression [" + expression + "]", t);
    }
  }
}
