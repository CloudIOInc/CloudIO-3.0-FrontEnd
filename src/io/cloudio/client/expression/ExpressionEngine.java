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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import io.cloudio.client.expression.types.BracesExpression;
import io.cloudio.client.expression.types.ConstantExpression;
import io.cloudio.client.expression.types.Expression;
import io.cloudio.client.expression.types.FunctionExpression;
import io.cloudio.client.expression.types.HashVariableExpression;
import io.cloudio.client.expression.types.OperatorExpression;
import io.cloudio.client.expression.types.VariableExpression;
import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Promise;
import io.cloudio.shared.IOException;

public class ExpressionEngine {
  private static final char CHAR_SPACE = ' ';
  private static final String EMPTY_STRING = "";
  private static final char CHAR_RIGHT_BRACKET = ')';
  private static final char CHAR_LEFT_BRACKET = '(';
  private static final String EMPTY_SINGLE_QUOTES = "''";
  private static final String HASH_EXP = "#{";
  private static final char SINGLE_QUOTE = '\'';
  private static final String NULL = "null";
  private static final char BACKTICK = '`';
  private static final String dynamicStringRegex = "(.*'\\s*\\+.*)|(.*\\+\\s*'.*)";
  private static final String terinaryRegex = "(\\w*\\?.+:)";
  private static final String staticStringRegex="^(true|false)$";
  /**
   * Definition of PI as a constant, can be used in expressions as variable.
   */
  public static final Double PI = new Double(
          "3.1415926535897932384626433832795028841971693993751058209749445923078164062862089986280348253421170679");

  /**
   * The cached RPN (Reverse Polish Notation) of the expression.
   */
  private static Map<String, Expression> rpnCache = new HashMap<String, Expression>();

  /**
   * All defined operators with name and implementation.
   */
  private static final Map<String, Operator> operators = new HashMap<String, Operator>();

  /**
   * All defined functions with name and implementation.
   */
  private static final Map<String, Function> functions = new HashMap<String, Function>();

  /**
   * All defined variables with name and value.
   */
  private static final Map<String, Object> variables = new HashMap<String, Object>();
  private static boolean IS_FUNCTIONS_INIT_DONE = false;
  static {
    Operators.init();
    // Functions.init();
    variables.put("PI", PI);
  }

  public ExpressionEngine() {

  }

  /**
   * Implementation of the <i>Shunting Yard</i> algorithm to transform an infix
   * expression to a RPN expression.
   * 
   * @param expression
   *          The input expression in infx.
   * @return A RPN representation of the expression, with each token as a list
   *         member.
   */
  private static List<Tokenizer.Token> shuntingYard(String expression) {
    List<Tokenizer.Token> outputQueue = new ArrayList<Tokenizer.Token>();
    Stack<Tokenizer.Token> stack = new Stack<Tokenizer.Token>();

    Tokenizer tokenizer = new Tokenizer(expression);

    Tokenizer.Token lastFunction = null, lastJavaIdentifier = null;
    Tokenizer.Token previousToken = null;
    Tokenizer.Token token;
    while (tokenizer.hasNext()) {
      token = tokenizer.next();
      if (Util.isNumber(token.getToken())) {
        outputQueue.add(token);
      } else if (Util.isConstant(token.getToken())) {
        outputQueue.add(token);
      } else if (Util.isHashVariable(token.getToken())) {
        outputQueue.add(token);
      } else if (functions.containsKey(token.getToken().toUpperCase())) {
        stack.push(token);
        lastFunction = token;
      } else if (Util.isBoolean(token.getToken())) {
        outputQueue.add(token);
      } else if (",".equals(token.getToken())) {
        while (!stack.isEmpty() && !"(".equals(stack.peek().getToken())) {
          outputQueue.add(stack.pop());
        }
        if (stack.isEmpty()) {
          throw new ExpressionException("Parse error for function '" + lastFunction.getToken() + "'");
        }
      } else if (operators.containsKey(token.getToken())) {
        Operator<?, ?> o1 = operators.get(token.getToken());
        Tokenizer.Token token2 = stack.isEmpty() ? null : stack.peek();
        while (token2 != null && operators.containsKey(token2.getToken())
                && ((o1.isLeftAssoc() && o1.getPrecedence() <= operators.get(token2.getToken()).getPrecedence())
                        || (o1.getPrecedence() < operators.get(token2.getToken()).getPrecedence()))) {
          outputQueue.add(stack.pop());
          token2 = stack.isEmpty() ? null : stack.peek();
        }
        stack.push(token);
      } else if ("(".equals(token.getToken())) {
        if (previousToken != null) {
          if (Util.isNumber(previousToken.getToken())) {
            throw new ExpressionException("Missing operator at character position " + tokenizer.getPos());
          }
          if (lastJavaIdentifier != null && previousToken.getToken().equals(lastJavaIdentifier.getToken())) {
            throw new ExpressionException(
                    "Invalid function [" + lastJavaIdentifier.getToken() + "] at character position "
                            + lastJavaIdentifier.getPos() + " of expression [" + expression + "]");
          }
          if (lastFunction != null && previousToken.getToken().equals(lastFunction.getToken())) {
            outputQueue.add(token);
          }
        }
        stack.push(token);
      } else if (")".equals(token.getToken())) {
        // outputQueue.add(token);
        while (!stack.isEmpty() && !"(".equals(stack.peek().getToken())) {
          outputQueue.add(stack.pop());
        }
        if (stack.isEmpty()) {
          throw new IOException("Developer Issue", "Mismatched parentheses");
        }
        // outputQueue.add(stack.pop());
        stack.pop();
        if (!stack.isEmpty() && functions.containsKey(stack.peek().getToken().toUpperCase())) {
          outputQueue.add(token);
          outputQueue.add(stack.pop());
        }
      } else if (variables.containsKey(token.getToken())) {
        outputQueue.add(token);
      } else if (isJavaIdentifierStart(token.getToken().charAt(0))) {
        outputQueue.add(token);
        lastJavaIdentifier = token;
      } else if (Character.isLetter(token.getToken().charAt(0))) {
        stack.push(token);
      }
      previousToken = token;
    }
    while (!stack.isEmpty()) {
      Tokenizer.Token element = stack.pop();
      if ("(".equals(element.getToken()) || ")".equals(element.getToken())) {
        throw new IOException("Developer Issue", "Mismatched parentheses");
      }
      if (!operators.containsKey(element.getToken())) {
        throw new IOException("Developer Issue", "Unknown operator or function: " + element.getToken());
      }
      outputQueue.add(element);
    }
    return outputQueue;
  }

  // public static Promise evalPromise(String expression, ExpressionContext
  // context) {
  // expression = expression.trim();
  // Deferred dfd = new Deferred();
  //
  // Stack<Object> stack = new Stack<Object>();
  // Set<String> vars = new HashSet<String>();
  // eval(dfd, stack, vars, 0, expression, context);
  //
  // return dfd.promise();
  // }
  //
  // private static void eval(final Deferred dfd, final Stack<Object> stack,
  // final Set<String> vars, final int rpnIndex, final String expression,
  // final ExpressionContext context) {
  // if (rpnIndex == getRPN(expression).size()) {
  // Object returnValue = stack.pop();
  // if (!stack.isEmpty()) {
  // dfd.reject(new IOException("Developer Issue", "Invalid expression [" +
  // expression +
  // "] unexpected value " + stack.pop()));
  // }
  // dfd.resolve(returnValue);
  // return;
  // }
  // String token = getRPN(expression).get(rpnIndex);
  // if (operators.containsKey(token)) {
  // Object v1 = stack.pop();
  // Object v2 = stack.pop();
  // if (!"=".equals(token)) {
  // if (v2 instanceof String && vars.contains((String) v2)) {
  // v2 = variables.get((String) v2);
  // }
  // }
  // if (v1 instanceof String && vars.contains((String) v1)) {
  // v1 = variables.get((String) v1);
  // }
  // stack.push(operators.get(token).eval(v2, v1, context));
  // } else if (functions.containsKey(token.toUpperCase())) {
  // Function<Object> f = functions.get(token.toUpperCase());
  // int len = stack.size();
  // ArrayList<Object> p = new ArrayList<Object>(f.getMaxParams() ==
  // Integer.MAX_VALUE ? len : f.getMaxParams());
  // Object obj = null;
  // for (int j = 0; j < len; j++) {
  // obj = stack.pop();
  // if (")".equals(obj)) {
  // continue;
  // }
  // if ("(".equals(obj)) {
  // break;
  // }
  // p.add(0, obj);
  // }
  // len = p.size();
  // for (int j = 0; j < len; j++) {
  // if ("VAR".equals(token.toUpperCase()) && j == 0) {
  // continue;
  // }
  //
  // obj = p.get(j);
  // if (obj instanceof String && vars.contains((String) obj)) {
  // p.remove(j);
  // p.add(j, variables.get((String) obj));
  // }
  // }
  // Object fResult = f.callEval(p, context);
  // if (fResult instanceof Promise) {
  // ((Promise) fResult).done(new io.cloudio.client.future.Function() {
  // public void f(Object result) {
  // stack.push(result);
  // eval(dfd, stack, vars, rpnIndex + 1, expression, context);
  // }
  // }).fail(new io.cloudio.client.future.Function() {
  // public void f(Exception e) {
  // dfd.reject(e);
  // }
  // });
  // return;
  // } else {
  // stack.push(fResult);
  // }
  // } else if (Util.isConstant(token)) {
  // stack.push(Util.stripQuotes(token));
  // } else if (Util.isHashVariable(token)) {
  // stack.push(context.resolveVariable(token.substring(2, token.length() -
  // 1)));
  // } else if (Util.isNumber(token)) {
  // stack.push(new Double(token));
  // } else if (Util.isBoolean(token)) {
  // stack.push("TRUE".equals(token.toUpperCase()));
  // } else if ("(".equals(token) || ")".equals(token)) {
  // stack.push(token);
  // } else if (Character.isJavaIdentifierStart(token.charAt(0))) {
  //
  // stack.push(token);
  // vars.add(token);
  //
  // // nextToken = i + 1 < size ? rpn.get(i + 1) : null;
  // // nextNextToken = i + 2 < size ? rpn.get(i + 2) : null;
  // // if ("VAR".equalsIgnoreCase(nextToken) ||
  // // "VAR".equalsIgnoreCase(nextNextToken)) {
  // // stack.push(token);
  // // } else {
  // // stack.push(variables.get(token)); // .round(mc));
  // // }
  // } else {
  // throw new ExpressionException("Unknown token " + token);
  // }
  // eval(dfd, stack, vars, rpnIndex + 1, expression, context);
  // }

  public static Expression compile(String expression) {
    expression = expression.trim();
    Expression exp = rpnCache.get(expression);
    if (exp != null) {
      return exp;
    }
    Set<String> vars = new HashSet<String>();
    int l = expression.length();
    if (expression.charAt(l - 1) == ';') {
      expression = expression.substring(0, l - 1).trim();
    }
    Stack<Expression> stack = new Stack<Expression>();
    List<Tokenizer.Token> rpn = getRPN(expression);
    Tokenizer.Token token = null;
    int size = rpn.size();
    Tokenizer.Token nextToken = null, nextNextToken = null;
    for (int i = 0; i < size; i++) {
      token = rpn.get(i);
      if (operators.containsKey(token.getToken())) {
        Expression v1 = stack.pop();
        if (stack.isEmpty()) {
          throw new ExpressionException("Parse error for '" + token.getToken() + "'");
        }
        Expression v2 = stack.pop();
        OperatorExpression operatorExpression = new OperatorExpression(expression, token,
                operators.get(token.getToken()), v2, v1);
        stack.push(operatorExpression);
      } else if (functions.containsKey(token.getToken().toUpperCase())) {
        Function<Object, Object> f = functions.get(token.getToken().toUpperCase());
        int len = stack.size();
        ArrayList<Expression> p = new ArrayList<Expression>(
                f.getMaxParams() == Integer.MAX_VALUE ? len : f.getMaxParams());
        Expression obj = null;
        for (int j = 0; j < len; j++) {
          obj = stack.pop();
          if (obj instanceof BracesExpression) {
            if (")".equals(((BracesExpression) obj).value())) {
              continue;
            } else if ("(".equals(((BracesExpression) obj).value())) {
              break;
            }
          }
          p.add(0, obj);
        }
        FunctionExpression functionExpression = new FunctionExpression(expression, token, f, p);
        stack.push(functionExpression);
      } else if (Util.isConstant(token.getToken())) {
        stack.push(new ConstantExpression(expression, token, Util.stripQuotes(token.getToken())));
      } else if (Util.isHashVariable(token.getToken())) {
        stack.push(new HashVariableExpression(expression, token,
                token.getToken().substring(2, token.getToken().length() - 1).trim()));
      } else if (Util.isNumber(token.getToken())) {
        stack.push(new ConstantExpression(expression, token, new Double(token.getToken())));
      } else if (Util.isBoolean(token.getToken())) {
        stack.push(new ConstantExpression(expression, token, "TRUE".equals(token.getToken().toUpperCase())));
      } else if ("(".equals(token.getToken()) || ")".equals(token.getToken())) {
        stack.push(new BracesExpression(expression, token, token.getToken()));
      } else if ("NULL".equals(token.getToken().toUpperCase())) {
        stack.push(new ConstantExpression.Null());
      } else if (isJavaIdentifierStart(token.getToken().charAt(0))) {

        stack.push(new VariableExpression(expression, token, token.getToken()));
        vars.add(token.getToken());

        // nextToken = i + 1 < size ? rpn.get(i + 1) : null;
        // nextNextToken = i + 2 < size ? rpn.get(i + 2) : null;
        // if ("VAR".equalsIgnoreCase(nextToken) ||
        // "VAR".equalsIgnoreCase(nextNextToken)) {
        // stack.push(token);
        // } else {
        // stack.push(variables.get(token)); // .round(mc));
        // }
      } else {
        throw new ExpressionException("Unknown token " + token.getToken());
      }
    }
    if (stack.isEmpty()) {
      throw new IOException("Developer Issue", "Incomplete expression [" + expression + "]");
    }
    Expression returnValue = stack.pop();
    if (!stack.isEmpty()) {
      throw new IOException("Developer Issue",
              "Invalid expression [" + expression + "] unexpected value " + stack.pop());
    }
    rpnCache.put(expression, returnValue);
    return returnValue;
  }

  private static boolean isJavaIdentifierStart(char ch) {
    return Character.isLetter(ch) || '_' == ch || '$' == ch;
  }

  /**
   * Evaluates the expression.
   * 
   * @param context
   * @return The result of the expression.
   */

  public static void resolvePromise(final Promise promise, final Deferred dfd, final IContext context) {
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

  public static String getExpressionFromTemplateLiterals(String literal) {
    if (literal.startsWith("`") && literal.endsWith("`")) {
      literal = literal.substring(1, literal.length() - 1);
      int inputLength = literal.length();
      int pos = 0;
      StringBuilder sb = new StringBuilder();
      StringBuilder token = new StringBuilder();
      sb.append("'");
      while (pos < inputLength) {
        char ch = literal.charAt(pos);
        if (ch == '$' && pos + 1 < inputLength && literal.charAt(pos + 1) == '{') {
          pos++;
          token = new StringBuilder();
          ch = literal.charAt(++pos);
          while (pos < inputLength && ch != '}' && ch != '(') {
            token.append(ch);
            ch = literal.charAt(++pos);
          }
          if (getFunction(token.toString().toUpperCase()) != null && ch == '(') {
            boolean isNestedFunction = false;
            token.append(ch);
            ch = literal.charAt(++pos);
            while (pos < inputLength && (ch != ')' || isNestedFunction)) {
              if (ch == '$') {
                token.append('#');
              } else {
                token.append(ch);
              }
              if (ch == '(') isNestedFunction = true;
              if (ch == ')') isNestedFunction = false;
              ch = literal.charAt(++pos);
            }
            isNestedFunction = false;
            sb.append("' + ").append(token).append(ch).append(" + '");

            ch = literal.charAt(++pos);
          } else {
            sb.append("' + ").append(HASH_EXP).append(token).append("} + '");
          }
        } else {
          token = new StringBuilder();
          while (pos < inputLength - 1 && ch != '(' && ch != ' ' && ch != ')'
                  && !(ch == '$' && pos + 1 < inputLength && literal.charAt(pos + 1) == '{')) {
            if (ch == '\'') {
              token.append('\\');
            }
            token.append(ch);
            ch = literal.charAt(++pos);
          }
          if (ch == '$' && pos + 1 < inputLength && literal.charAt(pos + 1) == '{') {
            sb.append(token);
            pos--;
          } else {
            sb.append(token).append(ch);
          }
        }
        pos++;
      }
      sb.append("'");
      return sb.toString();
    }
    return literal;
  }

  public static void main(String[] args) {
    Functions.initClient();
    String r = resolveTemplateLiterals("`testing'quote inside backtick`");
    System.out.println(r);
  }

  public static String resolveTemplateLiterals(String expression) {
    int inputLength = expression.length();
    int pos = 0;
    StringBuilder sb = new StringBuilder();
    while (pos < inputLength) {
      char ch = expression.charAt(pos);
      if (ch == '`') {
        StringBuilder strltr = new StringBuilder("`");
        pos++;
        ch = expression.charAt(pos);
        while (pos < inputLength && ch != '`') {
          pos++;
          strltr.append(ch);
          ch = expression.charAt(pos);
        }
        if (ch == '`') {
          strltr.append(ch);
        }
        sb.append(getExpressionFromTemplateLiterals(strltr.toString()));
      } else {
        sb.append(ch);
      }
      pos++;
    }
    return sb.toString();
  }

  public static void init(boolean isServer) {
    if (!IS_FUNCTIONS_INIT_DONE) {
      if (isServer) {
        Functions.initServer();
      } else {
        Functions.initClient();
      }
      IS_FUNCTIONS_INIT_DONE = true;
    }
  }

  public static Object eval(String expressionString, final IContext context) {
    if (expressionString == null || context == null || NULL.equalsIgnoreCase(expressionString.trim())) {
      return null;
    }
    if (EMPTY_SINGLE_QUOTES.equalsIgnoreCase(expressionString.trim())) {
      return "";
    }
    init(context.isServer());
    if (expressionString.length() == 0) return null;

    if (isTemplateLiterals(expressionString)) {
      String resolvedExpression = resolveTemplateLiterals(expressionString);
      if (resolvedExpression != null && resolvedExpression.length() > 0) {
        expressionString = resolvedExpression;
      } else {
        return "";
      }
    }

    expressionString = expressionString.trim();

    Expression expression = compile(expressionString);
    Object value = expression.eval(context);
    if (value instanceof Promise) {
      final Deferred dfd = new Deferred();
      resolvePromise((Promise) value, dfd, context);
      return dfd.promise();
    } else {
      return value;
    }
  }

  /**
   * Evaluates the expression.
   * 
   * @return The result of the expression.
   */
  // public static Object eval2(String expression, ExpressionContext context) {
  // Set<String> vars = new HashSet<String>();
  //
  // expression = expression.trim();
  // int l = expression.length();
  // if (expression.charAt(l - 1) == ';') {
  // expression = expression.substring(0, l - 1).trim();
  // }
  // Stack<Object> stack = new Stack<Object>();
  // List<String> rpn = getRPN(expression);
  // String token = null;
  // int size = rpn.size();
  // String nextToken = null, nextNextToken = null;
  // for (int i = 0; i < size; i++) {
  // token = rpn.get(i);
  // if (operators.containsKey(token)) {
  // Object v1 = stack.pop();
  // Object v2 = stack.pop();
  // if (!"=".equals(token)) {
  // if (v2 instanceof String && vars.contains((String) v2)) {
  // v2 = variables.get((String) v2);
  // }
  // }
  // if (v1 instanceof String && vars.contains((String) v1)) {
  // v1 = variables.get((String) v1);
  // }
  // stack.push(operators.get(token).eval(v2, v1, context));
  // } else if (functions.containsKey(token.toUpperCase())) {
  // Function<Object> f = functions.get(token.toUpperCase());
  // int len = stack.size();
  // ArrayList<Object> p = new ArrayList<Object>(f.getMaxParams() ==
  // Integer.MAX_VALUE ? len : f.getMaxParams());
  // Object obj = null;
  // for (int j = 0; j < len; j++) {
  // obj = stack.pop();
  // if (")".equals(obj)) {
  // continue;
  // }
  // if ("(".equals(obj)) {
  // break;
  // }
  // p.add(0, obj);
  // }
  // len = p.size();
  // for (int j = 0; j < len; j++) {
  // if ("VAR".equals(token.toUpperCase()) && j == 0) {
  // continue;
  // }
  //
  // obj = p.get(j);
  // if (obj instanceof String && vars.contains((String) obj)) {
  // p.remove(j);
  // p.add(j, variables.get((String) obj));
  // }
  // }
  // Object fResult = f.callEval(p, context);
  // stack.push(fResult);
  // } else if (Util.isConstant(token)) {
  // stack.push(Util.stripQuotes(token));
  // } else if (Util.isHashVariable(token)) {
  // stack.push(context.resolveVariable(token.substring(2, token.length() -
  // 1)));
  // } else if (Util.isNumber(token)) {
  // stack.push(new Double(token));
  // } else if (Util.isBoolean(token)) {
  // stack.push("TRUE".equals(token.toUpperCase()));
  // } else if ("(".equals(token) || ")".equals(token)) {
  // stack.push(token);
  // } else if (Character.isJavaIdentifierStart(token.charAt(0))) {
  //
  // stack.push(token);
  // vars.add(token);
  //
  // // nextToken = i + 1 < size ? rpn.get(i + 1) : null;
  // // nextNextToken = i + 2 < size ? rpn.get(i + 2) : null;
  // // if ("VAR".equalsIgnoreCase(nextToken) ||
  // // "VAR".equalsIgnoreCase(nextNextToken)) {
  // // stack.push(token);
  // // } else {
  // // stack.push(variables.get(token)); // .round(mc));
  // // }
  // } else {
  // throw new ExpressionException("Unknown token " + token);
  // }
  // }
  // Object returnValue = stack.pop();
  // if (!stack.isEmpty()) {
  // throw new IOException("Developer Issue", "Invalid expression [" +
  // expression +
  // "] unexpected value " + stack.pop());
  // }
  // return returnValue;
  // }

  /**
   * Adds an operator to the list of supported operators.
   * 
   * @param operator
   *          The operator to add.
   * @return The previous operator with that name, or <code>null</code> if there
   *         was none.
   */
  public static <T, R> Operator<T, R> addOperator(Operator<T, R> operator) {
    return operators.put(operator.getOper(), operator);
  }

  public static Operator getOperator(String name) {
    return operators.get(name);
  }

  public static Function getFunction(String name) {
    return functions.get(name);
  }

  public static boolean isOperator(String name) {
    return operators.containsKey(name);
  }

  private static boolean containsTernary(String s) {
    // s is already trimmed and checked for not null/empty
    return s.matches(terinaryRegex);
  }

  private static boolean isStringConstant(String expression) {
    // expression already trimmed and checked for not null/empty
    return expression.charAt(0) == SINGLE_QUOTE && expression.charAt(expression.length() - 1) == SINGLE_QUOTE;
  }

  private static boolean containsExpression(String s) {
    // s is already trimmed and checked for not null/empty
    return s.contains(HASH_EXP) || s.matches(dynamicStringRegex) || s.toLowerCase().matches(staticStringRegex) || isStringConstant(s);
  }

  public static boolean isExpression(String text) {
    if (text == null) {
      return false;
    }
    text = text.trim();
    if (EMPTY_STRING.equals(text)) {
      return false;
    }
    return isExpressionString(text);
  }

  private static boolean isExpressionString(String text) {
    // text is already trimmed and checked for not null/empty
    init(false);
    return (containsExpression(text)
            || containsTernary(text) || NULL.equalsIgnoreCase(text)
            || EMPTY_SINGLE_QUOTES.equals(text)
            || isAllFunctions(text)) || isTemplateLiterals(text);
  }

  public static boolean isTemplateLiterals(String text) {
    if (text == null) return false;
    Long count = text.chars().filter(ch -> ch == BACKTICK).count();
    if (count != null && count > 0 && count.intValue() % 2 == 0) {
      return true;
    }
    return false;
  }

  // checks every word before the open parenthesis
  private static boolean isAllFunctions(String text) {
    if (text.indexOf(CHAR_LEFT_BRACKET) == -1 || text.indexOf(CHAR_RIGHT_BRACKET) == -1) {
      return false;
    }
    StringBuilder token = new StringBuilder();
    int len = text.length();
    char c;
    loop: for (int i = 0; i < len; i++) {
      c = text.charAt(i);
      switch (c) {
      case CHAR_LEFT_BRACKET: {
        if (token.length() == 0 || getFunction(token.toString().toUpperCase()) == null) {
          return false;
        }
        break loop;
      }
      case CHAR_SPACE:
        token.setLength(0);
      default:
        token.append(c);
      }
    }
    return true;
  }

  /**
   * Adds a function to the list of supported functions
   * 
   * @param function
   *          The function to add.
   * @return The previous operator with that name, or <code>null</code> if there
   *         was none.
   */
  public static Function<?, ?> addFunction(Function<?, ?> function) {
    return functions.put(function.getName(), function);
  }

  public static void addVariable(String name, Object value) {
    variables.put(name, value);
  }

  public static boolean hasVariable(String name) {
    return variables.containsKey(name);
  }

  public static Object getVariable(String name) {
    if (!variables.containsKey(name)) {
      return name;
    }
    return variables.get(name);
  }

  /**
   * Cached access to the RPN notation of this expression, ensures only one
   * calculation of the RPN per expression instance. If no cached instance
   * exists, a new one will be created and put to the cache.
   * 
   * @return The cached RPN instance.
   */
  private static List<Tokenizer.Token> getRPN(String expression) {
    return shuntingYard(expression);
  }

  /**
   * Get a string representation of the RPN (Reverse Polish Notation) for this
   * expression.
   * 
   * @return A string with the RPN representation for this expression.
   */
  public static String toRPN(String expression) {
    expression = expression.trim();
    return Arrays.toString(getRPN(expression).toArray());
  }

  public static Function[] getAllFunctions() {
    init(false);
    return functions.values().toArray(new Function[functions.size()]);
  }

  public static String[] getAllOperators() {
    init(false);
    return operators.keySet().toArray(new String[operators.size()]);
  }
}
