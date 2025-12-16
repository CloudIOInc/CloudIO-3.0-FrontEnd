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

import java.text.ParseException;

import io.cloudio.client.context.PlatformContext;

public interface IContext {
  public Object resolveVariable(String variable);

  public boolean isRunning();

  public boolean isComplete();

  public boolean isSuccess();

  public Throwable getError();

  public void setError(Throwable t);

  public PlatformContext getPlatformContext();

  public boolean isServer();

  public String formateDate(Object date, String format);

  String addDate(Object date, Object diff, String mode) throws ParseException;

  Double diffDate(Object from, Object to, String mode) throws ParseException;

}
