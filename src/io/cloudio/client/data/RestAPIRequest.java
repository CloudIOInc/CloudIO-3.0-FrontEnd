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

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.immutablejs.Map;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class RestAPIRequest {

  @JsOverlay
  public static RestAPIRequest create() {
    RestAPIRequest r = new RestAPIRequest();
    r.params = JsPlainObj.$jsPlainObj("executeCountSql", "N", "exactMatchAll", "Y");
    r.limit = 20;
    r.offset = 0;
    r.data = new JsPlainObj();
    r.select = JsArray.create();
    r.isPivot = false;
    return r;
  }

  @JsOverlay
  public final RestAPIRequest clone() {
    RestAPIRequest r = RestAPIRequest.create();
    r._rc = this._rc;
    r._puid = this._puid;
    r.configuration = this.configuration;
    r.data = this.data;
    r.distinct = this.distinct;
    r.filterConfigs = this.filterConfigs;
    r.groupByConfigs = this.groupByConfigs;
    r.itemData = this.itemData;
    r.limit = this.limit;
    r.loadOnStartup = this.loadOnStartup;
    r.offset = this.offset;
    r.orderBy = this.orderBy;
    r.parent = this.parent;
    r.params = this.params;
    r.select = this.select;
    r.sessionId = this.sessionId;
    r.whereClause = this.whereClause;
    r.whereClauseParams = this.whereClauseParams;
    r.isPivot = this.isPivot;
    return r;
  }

  public int limit;
  public int offset;
  public String _rc;
  public String _puid;
  public String sessionId;
  public JsPlainObj parent;
  public JsPlainObj data;
  public JsPlainObj params;
  public String whereClause;
  public String loadOnStartup;
  public String orderBy;
  public Array<String> select;
  public Array<Object> whereClauseParams;
  public String distinct;
  public Array<StringMap<Object>> filterConfigs;
  public Array<JsPlainObj> groupByConfigs;
  public StringMap<Object> configuration;
  public Map<Object> itemData;
  public boolean isPivot;
}
