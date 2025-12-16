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

import gwt.interop.utils.client.plainobjects.JsPlainObj;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.Map;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class Context {
  private Map<Object> map;

  public Context(Map<Object> map) {
    this.map = map;
  }

  public static Context create() {
    return new Context(Immutable.fromJS(JsPlainObj.$jsPlainObj("developer", JsPlainObj.$jsPlainObj("enabled", true))));
  }

  // public boolean isDeveloperMode() {
  // return map.isIn("developer.enabled");
  // }
  //
  // public Context toggleDeveloperMode() {
  // return new
  // Context(map.setIn(Immutable.List(JsArray.create("developer.enabled".split("\\."))),
  // !isDeveloperMode()));
  // }

}
