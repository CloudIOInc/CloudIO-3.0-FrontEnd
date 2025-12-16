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

package io.cloudio.client.metadata;

import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.shared.collections.StringMap;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "IOGlobal.stateService")
public class StateService {

  public native void go(String state, StringMap params);

  @JsProperty(name = "current.name")
  public native String getCurrentStateName();

  @JsProperty(name = "current")
  public native JsStringMap current();

  @JsProperty
  public native StringMap<Object> getParams();

}
