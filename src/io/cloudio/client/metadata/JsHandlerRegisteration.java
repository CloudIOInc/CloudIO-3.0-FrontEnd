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

import com.google.gwt.event.shared.HandlerRegistration;

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(namespace = JsPackage.GLOBAL, name = "Object")
public class JsHandlerRegisteration {

  HandlerRegistration handlerRegistration;

  protected JsHandlerRegisteration(HandlerRegistration handlerRegistration) {
    this.handlerRegistration = handlerRegistration;
  }

  public void removeHandler() {
    handlerRegistration.removeHandler();
  }

}
