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

package io.cloudio.client.immutablejs;

import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "Immutable")
public class Seq {
  public native <V> Map<V> toMap();

  public native <V> V get(String key);

  public native <V> List<V> toList();
}
