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

import jsinterop.annotations.JsConstructor;

/**
 * Abstract definition of a supported operator. An operator is defined by its
 * name (pattern), precedence and if it is left- or right associative.
 */

public abstract class Operator<T, R> {
  /**
   * This operators name (pattern).
   */
  public String oper;
  /**
   * Operators precedence.
   */
  private int precedence;
  /**
   * Operator is left associative.
   */
  private boolean leftAssoc;

  /**
   * Creates a new operator.
   * 
   * @param oper
   *          The operator name (pattern).
   * @param precedence
   *          The operators precedence.
   * @param leftAssoc
   *          <code>true</code> if the operator is left associative, else
   *          <code>false</code>.
   */
  @JsConstructor
  public Operator(String oper, int precedence, boolean leftAssoc) {
    this.oper = oper;
    this.precedence = precedence;
    this.leftAssoc = leftAssoc;
  }

  @Override
  public String toString() {
    return oper + " [" + precedence + "-" + (leftAssoc ? "leftAssoc" : "rightAssoc") + "]";
  }

  public String getOper() {
    return oper;
  }

  public int getPrecedence() {
    return precedence;
  }

  public boolean isLeftAssoc() {
    return leftAssoc;
  }

  /**
   * Implementation for this operator.
   * 
   * @param v1
   *          Operand 1.
   * @param v2
   *          Operand 2.
   * @return The result of the operation.
   */
  public abstract R eval(T v1, T v2, IContext context);
}
