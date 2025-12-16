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

import jsinterop.annotations.JsConstructor;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsType;

/**
 * Abstract definition of a supported expression function. A function is defined
 * by a name, the number of parameters and the actual processing implementation.
 */

@JsType(namespace = "iogwt")
public abstract class Function<T, V> {

  public String category;
  public int maxParams;
  public int minParams;
  public String name;
  private String upperName;

  @JsConstructor
  public Function(String name, int minParams, int maxParams) {
    this.name = name;
    this.upperName = name.toUpperCase();
    this.minParams = minParams;
    this.maxParams = maxParams;
  }

  @JsIgnore
  public V callEval(List<T> parameters, IContext context) {
    if (parameters.size() < minParams || parameters.size() > maxParams) {
      throw new RuntimeException("Wrong number of parameters passed to function '" + name + ", expected "
              + (minParams == maxParams ? minParams : (minParams + " - " + maxParams)) + " passed "
              + parameters.size());
    }
    return eval(parameters, context);
  }

  /**
   * Implementation for this function.
   * 
   * @param parameters
   *          Parameters will be passed by the expression evaluator as a
   *          {@link List} of {@link Double} values.
   * @return The function must return a new {@link Double} value as a computing
   *         result.
   */
  @JsIgnore
  public abstract V eval(List<T> parameters, IContext context);

  public String getCategory() {
    return category;
  }

  public int getMaxParams() {
    return maxParams;
  }

  public int getMinParams() {
    return minParams;
  }

  public String getName() {
    return upperName;
  }

  public int getNumParams() {
    return minParams;
  }

  public String getUserFriendlyName() {
    return name;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  @Override
  public String toString() {
    return name + " [" + minParams + "-" + maxParams + "]";
  }
}
