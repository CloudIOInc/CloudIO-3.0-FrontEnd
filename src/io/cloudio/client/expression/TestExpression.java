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

import com.google.gwt.dom.client.Element;

import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Promise;

public class TestExpression {

  public static void render(Element e) {
    String template = "<div class=\"panel widget bg-purple\">\n" + "      <div class=\"row row-table\">\n"
            + "        <div class=\"col-xs-4 text-center bg-purple-dark pv-lg\">\n"
            + "          <em class=\"icon-globe fa-3x\"></em>\n" + "        </div>\n"
            + "        <div class=\"col-xs-8 pv-lg\">\n" + "          <div class=\"h2 mt0\">\n"
            + "            $ 50,000 <small></small>\n" + "          </div>\n"
            + "          <div class=\"text-uppercase\">Quota</div>\n" + "        </div>\n" + "      </div>\n"
            + "    </div>";

    e.setInnerHTML(template);

  }

  public static void amain(String[] args) {
    final Deferred dfd = new Deferred();
    final Deferred dfd2 = new Deferred();
    dfd2.resolve("test");

    Promise promise2 = dfd2.promise();

    Promise promise = dfd.promise();

    Deferred.when(promise2).done(new io.cloudio.client.future.Function() {
      @Override
      public void f(Object result) {
        dfd.resolve(result);
      }
    }).fail(new io.cloudio.client.future.Function() {
      public void f(Throwable t) {
        t.printStackTrace();
      }
    });

    Deferred.when(promise2).done(new io.cloudio.client.future.Function() {
      @Override
      public void f(Object result) {
        System.out.println("resolved " + result);
      }
    }).fail(new io.cloudio.client.future.Function() {
      public void f(Throwable t) {
        t.printStackTrace();
      }
    });

    Deferred.when(promise).done(new io.cloudio.client.future.Function() {
      @Override
      public void f(Object result) {
        System.out.println("resolved " + result);
      }
    }).fail(new io.cloudio.client.future.Function() {
      public void f(Throwable t) {
        t.printStackTrace();
      }
    });
  }

  public static void main(String[] args) {

    Promise promise = null;
    String ex = "concat(concat('a', 'b', 'c'), 'x', concat('a', 'b b', 'c'))";
    ex = "if(1, print('left1') && print('left2') && concat('a', 'b', 'c'), print(concat(null, 'b', 'c')) || print('right1' + 'test') || print('right2' + 'test'))";

    ex = "concat(#{HzParties.test}, ' ' +  #{ xyz } + 'end')";

    // ex = "decode(d, sysdate(), 'onea', 2, 'twoa')";
    ex = "concatp( charatp(concatp( charatp('aa', 1), charatp('bbb', 1)), 1), charatp(concatp( charatp('cc', 1), charatp('ddd', 1)), 1))";
    // ex = "concat( charatp(concat( charat('aa', 1), charat('bbb', 1)), 3),
    // charat(concat( charat('cc', 1), charat('ddd', 1)), 1))";
    // ex = "FORMAT(999999,'M')";

    // ex = "if(PROMISE('a') == 'a', 'a', 'b')";
    // System.out.println(ex);
    // System.out.println(ExpressionEngine.toRPN(ex));

    ex = "'a' + 'b'";
    Object result = ExpressionEngine.eval(ex, new ExpressionContext(null, null, null));
    System.out.println(result);
    ex = "test";

    // ExpressionContext context = new ExpressionContext();
    // // DataStore ds = DataStore.get("HzParties");
    // // Record record = ds.getCurrentRecord();
    // // context.setRecord(record);
    // Object value = ExpressionEngine.eval(ex, context);
    // if (value instanceof Promise) {
    // promise = (Promise) value;
    // promise.done(new io.cloudio.client.future.Function() {
    // public void f(Object result) {
    // System.out.println(result);
    // System.exit(0);
    // }
    // }).fail(new io.cloudio.client.future.Function() {
    // public void f(Throwable e) {
    // e.printStackTrace();
    // System.exit(0);
    // }
    // });
    // } else {
    // System.out.println(value);
    // }

    // String ex = "subStr('test', 1)";
    // // ex = "-1+2";
    // Object result = Expression.eval(ex, new Expression.ExpressionContext());
    // System.out.println(result);
    // Object result = null;
    // result =
    // Expression.eval(" concat(#{test.test}, ' ' + #{ xyz } + 'end') ", new
    // Expression.ExpressionContext());
    // long start = System.currentTimeMillis();
    // for (int i = 0; i < 1000; i++) {
    // result =
    // Expression.eval(" concat(#{test.test}, ' ' + #{ xyz } + 'end') ", new
    // Expression.ExpressionContext());
    // }
    // long end = System.currentTimeMillis();
    // System.out.println("1: " + (end - start) + "ms");
    //
    // start = System.currentTimeMillis();
    // for (int i = 0; i < 1000; i++) {
    // result =
    // Expression.eval(" concat(#{test.test}, ' ' + #{ xyz } + 'end') ", new
    // Expression.ExpressionContext());
    // }
    // end = System.currentTimeMillis();
    // System.out.println("2: " + (end - start) + "ms");
    //
    // start = System.currentTimeMillis();
    // for (int i = 0; i < 1000; i++) {
    // result =
    // Expression.eval(" concat(#{test.test}, ' ' + #{ xyz } + 'end') ", new
    // Expression.ExpressionContext());
    // }
    // end = System.currentTimeMillis();
    // System.out.println("3: " + (end - start) + "ms");
    //
    // System.out.println("done");

    // System.out.println(toRPN(" concat(#{test.test}, ' ' + #{ xyz } + 'end')
    // "));

    // String ex =
    // "var(a,10);Var(test,a+1); test = test + 2; test = test * 2; test-1 ;";
    // // String
    // ex = "if(true&&true,1+1,2+2)";
    // ex = " 1 + ( ( 2 - 3 ) ) * 4 ";
    // ex = "concat(concat('a', 'b', 'c'),'x', concat('a', 'b', 'c'))";
    // System.out.println(ex);
    // System.out.println(toRPN(ex));
    // // ex = "-1+2";
    // Object r = Expression.eval(ex, new Expression.ExpressionContext());
    // System.out.println(r);

    // Expression expression = new Expression("1+1/3");
    // result = expression.eval();
    // expression.setPrecision(2);
    // result = expression.eval();
    //
    // System.out.println("1+1/3 = " + result);
    //
    // result = new Expression("(3.4 + -4.1)/2").eval();
    // System.out.println("(3.4 + -4.1)/2 = " + result);
    //
    // result = new Expression("SQRT(a^2 + b^2)").with("a", "2.4").and("b",
    // "9.253").eval();
    // System.out.println("SQRT(a^2 + b^2) = " + result);
    //
    // Double a = new Double("2.4");
    // Double b = new Double("9.235");
    // result = new Expression("SQRT(a^2 + b^2)").with("a", a).and("b",
    // b).eval();
    // System.out.println("SQRT(a^2 + b^2) = " + result);
    //
    // result = new
    // Expression("2.4/PI").setPrecision(128).setRoundingMode(RoundingMode.UP).eval();
    // System.out.println("2.4/PI = " + result);
    //
    // result = new Expression("random() > 0.5").eval();
    // System.out.println("random() > 0.5 = " + result);
    //
    // result = new Expression("not(x<7 || sqrt(max(x,9)) <= 3)").with("x",
    // "22.9").eval();
    // System.out.println("not(x<7 || sqrt(max(x,9)) <= 3) = " + result);
  }

}
