
package io.cloudio.client.expression.functions;

import java.util.List;

import io.cloudio.client.expression.DeferredFunction;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.expression.types.ConstantExpression;
import io.cloudio.client.expression.types.Expression;
import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Promise;

public class IfFunction extends DeferredFunction {

  public IfFunction() {
    super("if", 3, 3);
  }

  private void resolvePromise(final Promise promise, final Deferred dfd, List<Expression> parameters,
          final IContext context) {
    if (!context.isRunning()) {
      dfd.reject(context.getError());
    }
    promise.done(new io.cloudio.client.future.Function() {
      @Override
      public void f(Object result) {
        if (result instanceof Promise) {
          resolvePromise((Promise) result, dfd, parameters, context);
        } else {
          dfd.resolve(evalIf(result, parameters, context));
        }
      }
    }).fail(new io.cloudio.client.future.Function() {
      public void f(Throwable t) {
        context.setError(t);
        dfd.reject(t);
      }
    });
  }

  @Override
  public Expression eval(List<Expression> parameters, IContext context) {
    Expression expression = (Expression) parameters.get(0);
    Object value = expression.eval(context);
    if (value instanceof Promise) {
      final Deferred dfd = new Deferred();
      resolvePromise((Promise) value, dfd, parameters, context);
      return new ConstantExpression(expression.getExpression(), expression.getToken(), dfd.promise());
    }
    return evalIf(value, parameters, context);
  }

  private Expression evalIf(Object value, List<Expression> parameters, IContext context) {
    if (value == null || (value instanceof Boolean && !((Boolean) value))) {
      return parameters.get(2);
    } else if (value instanceof Double && ((Double) value).doubleValue() == 0d) {
      return parameters.get(2);
    } else {
      return parameters.get(1);
    }
  }

}
