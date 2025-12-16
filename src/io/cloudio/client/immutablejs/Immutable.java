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

import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@SuppressWarnings("unused")
@JsType(isNative = true, namespace = JsPackage.GLOBAL)
public class Immutable {
  public native static <V> Map<V> Map();

  public native static <V> Map<V> Map(Object json);

  public native static <V> OrderedMap<V> OrderedMap();

  public native static <V> OrderedMap<V> OrderedMap(Object json);

  public native static Seq Seq();

  public native static <V> List<V> List();

  public native static <V> List<V> List(Object array);

  public native static boolean is(Object first, Object second);

  public native static boolean isKeyed(Object any);

  public native static boolean isIndexed(Seq any);

  public native static boolean isImmutable(Object any);

  public native static <T> T fromJS(Object any, ReviverCallback callback);

  public native static <T> T fromJS(Object any);

}