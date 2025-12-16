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
import io.cloudio.client.immutablejs.List;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "iogwt")
public class RecentSQLs {

  public native void processQuery(RestAPIResponse json, String dataSourceAlias, String pageState);
  
  public native void processQueryFailure(RestAPIResponse json, String dataSourceAlias, String pageState);

  public native void processPost(Array<StringMap<Object>> json, String dataSourceAlias, String pageState);

  public native void clear();

  public native List<StringMap<Object>> getRecentSQLs();

}