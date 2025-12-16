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

import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.data.IO;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "iogwt.react")
public class IOReactAPI {

  public native static void startReact(BaseProps rootProps);

  public native static IO getIO();

}
