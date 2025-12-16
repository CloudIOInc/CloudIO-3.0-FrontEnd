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

/**
 * Abstract definition of a supported expression function. A function is defined
 * by a name, the number of parameters and the actual processing implementation.
 */

public abstract class NoParamFunction<V> extends Function<Object, V> {

  public NoParamFunction(String name) {
    super(name, 0, 0);
  }

  public V eval(List<Object> parameters, IContext context) {
    return eval(context);
  }

  public abstract V eval(IContext context);
}
