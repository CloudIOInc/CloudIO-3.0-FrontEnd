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

import java.util.ArrayList;
import java.util.List;

import io.cloudio.client.expression.DeferredFunction;
import io.cloudio.client.expression.ExpressionException;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.Tokenizer;
import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Promise;

public class FunctionExpression extends Expression {
  List<Expression> parameters;
  Function function;

  public FunctionExpression(String expression, Tokenizer.Token token, Function function,
          List<Expression> parameters) {
    super(expression, token);
    this.function = function;
    this.parameters = parameters;
  }

  @Override
  public Object eval(final IContext context) {
    return this.evalLocal(this.parameters, context);
  }

  private void resolvePromise(final Promise promise, final Deferred dfd, final IContext context) {
    if (!context.isRunning()) {
      dfd.reject(context.getError());
    }
    promise.done(new io.cloudio.client.future.Function() {
      @Override
      public void f(Object result) {
        if (result instanceof Promise) {
          resolvePromise((Promise) result, dfd, context);
        } else {
          dfd.resolve(result);
        }
      }
    }).fail(new io.cloudio.client.future.Function() {
      public void f(Throwable t) {
        context.setError(t);
        dfd.reject(t);
      }
    });
  }

  private Object evalLocal(List<Expression> parameters, final IContext context) {
    try {
      if (!context.isRunning()) {
        return null;
      }
      if (function instanceof DeferredFunction) {
        Expression exp = ((DeferredFunction) function).callEval(parameters, context);
        return resolveExpression(exp, context);
      } else {
        List<Object> paramValues = new ArrayList<Object>();
        boolean hasPromise = false;
        Object val;
        for (Expression exp : parameters) {
          val = resolveExpression(exp, context);
          if (val instanceof Promise) {
            hasPromise = true;
          }
          paramValues.add(val);
        }
        if (!hasPromise) {
          try {
            return function.callEval(paramValues, context);
          } catch (Throwable t) {
            throw new ExpressionException(
                    "Error calling " + function.getUserFriendlyName() + " at position " + getToken().getPos() + " ["
                            + t.getMessage() + "]");
          }
        } else {
          final Deferred dfd = new Deferred();
          Deferred.when(paramValues.toArray()).done(new io.cloudio.client.future.Function() {
            @Override
            public Object f(Object... results) {
              try {
                List<Expression> paramValues = new ArrayList<Expression>(results.length);
                for (int i = 0; i < results.length; i++) {
                  Expression ex = parameters.get(i);
                  paramValues
                          .add(new ConstantExpression(ex.getExpression(), ex.getToken(), results[i]));
                }
                Object result = evalLocal(paramValues, context);
                if (result instanceof Promise) {
                  resolvePromise((Promise) result, dfd, context);
                } else {
                  dfd.resolve(result);
                }
              } catch (Throwable t) {
                context.setError(t);
                dfd.reject(resolveError(t));
              }
              return true;
            }
          }).fail(new io.cloudio.client.future.Function() {
            public void f(Throwable t) {
              dfd.reject(resolveError(t));
            }
          });
          return dfd.promise();
        }
      }
    } catch (Throwable t) {
      throw resolveError(t);
    }
  }

  @Override
  public String toString() {
    return function.getUserFriendlyName();
  }
}
