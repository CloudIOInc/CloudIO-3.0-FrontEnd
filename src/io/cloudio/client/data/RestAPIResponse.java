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

package io.cloudio.client.data;

import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class RestAPIResponse {
  public String errorMessage;
  public String errorTitle;
  public Array<StringMap<Object>> data;
  public String $error;
  public double elapsed;
  public String dataSource;
  public String offset;
  public double totalLength;
  public double queryElapsed;
  public double timeStamp;
  public String sql;
  public String sessionExpired;
  public double wire;

  @JsOverlay
  public final boolean isSessionExpired() {
    return "Y".equals(this.sessionExpired);
  }
}
