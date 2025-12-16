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
package io.cloudio.client;

import com.google.gwt.dom.client.InputElement;

import gwt.react.client.proptypes.ReactRefCallback;

public final class IOReactRefCallback implements ReactRefCallback {

  InputElement input;

  public InputElement getInput() {
    return input;
  }

  @Override
  public void passRef(Object refElement) {
    // // Console.log("second input " + refElement == null ? "null" :
    // refElement.getClass().getName());

    if (refElement instanceof InputElement) {
      input = (InputElement) refElement;
      // Console.log("second input " + ((InputElement) refElement).getNodeName());
    }
  }
}
