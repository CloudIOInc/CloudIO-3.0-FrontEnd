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

public class Util {
  public static native void register(String name, Object itemData) /*-{
		$wnd.io = $wnd.io || {};
		$wnd.io.metadata = $wnd.io.metadata || {};
		$wnd.io.metadata[name] = itemData;
  }-*/;
}
