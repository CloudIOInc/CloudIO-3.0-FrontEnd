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

import io.cloudio.client.expression.DeferredOperator;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Operator;
import io.cloudio.client.expression.Tokenizer;
import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Function;
import io.cloudio.client.future.Promise;

public class OperatorExpression extends Expression {
  Expression leftOperand;
  Operator operator;
  Expression rightOperand;

  public OperatorExpression(String expression, Tokenizer.Token token, Operator operator, Expression leftOperand,
          Expression rightOperand) {
    super(expression, token);
    this.operator = operator;
    this.leftOperand = leftOperand;
    this.rightOperand = rightOperand;
  }

  @Override
  public Object eval(final IContext context) {
    try {
      if (operator instanceof DeferredOperator) {
        Object expression = ((DeferredOperator<Expression, Object>) operator).eval(leftOperand, rightOperand,
                context);
        return resolveExpression(expression, context);
      } else {
        Object leftValue = resolveExpression(leftOperand, context);
        Object rightValue = resolveExpression(rightOperand, context);
        if (leftValue instanceof Promise || rightValue instanceof Promise) {
          Object[] objects = new Object[] { leftValue, rightValue };
          final Deferred dfd = new Deferred();
          Deferred.when(objects).done(new Function() {
            public Object f(Object[] results) {
              Object obj = null;
              try {
                obj = operator.eval(results[0], results[1], context);
                dfd.resolve(obj);
              } catch (Throwable t) {
                dfd.reject(resolveError(t));
              }
              return true;
            }
          }).fail(new Function() {
            public void f(Throwable t) {
              dfd.reject(t);
            }
          });
          return dfd.promise();
        } else {
          return operator.eval(leftValue, rightValue, context);
        }
      }
    } catch (Throwable t) {
      throw resolveError(t);
    }
  }

  public Expression getLeftOperand() {
    return leftOperand;
  }

  public Operator getOperator() {
    return operator;
  }

  public Expression getRightOperand() {
    return rightOperand;
  }

  @Override
  public String toString() {
    return operator.getOper();
  }
}
