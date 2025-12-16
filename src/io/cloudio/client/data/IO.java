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

import elemental2.promise.Promise;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.ReviverCallback;
import io.cloudio.client.metadata.EventHandler;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.metadata.StateService;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(isNative = true)
public class IO {

  public native <T> T fromJS(Object any, ReviverCallback callback);

  public native String uuid();

  public native Moment moment();

  public native Lodash lodash();

  public native Moment moment(Object obj);

  @JsProperty(name = "stateService")
  public native StateService getStateService();

  @JsProperty(name = "totalAbstracts")
  public native double getTotalAbstracts();

  public native Object ioComponentWrapper(Object component, BaseProps props);

  public native boolean isExtraSmallScreen();

  public native boolean isSmallScreen();

  public native boolean isMediumScreen();

  public native boolean isLargeScreen();

  public native boolean isExtraLargeScreen();

  public native boolean isSmallScreenUp();

  public native boolean isMediumScreenUp();

  public native boolean isLargeScreenUp();

  public native Object undefined();

  public native Object wrapDataSource(Object component, BaseProps props);

  public native Object hocWrapper(Object component, BaseProps props);

  public native Object hoverWrapper(Object component, BaseProps props);

  public native Object pulseWrapper(Object component, BaseProps props);

  public native Object preRenderWrapper(Object component, BaseProps props);

  @JsProperty(name = "recentSQLs")
  public native RecentSQLs recentSQLs();

  public native boolean isInIframe();

  public native IO getParent();

  @JsProperty(name = "id")
  public native String getID();

  @JsProperty(name = "platform")
  public native Platform getPlatform();

  public native Double getGlobalFocusSequence();

  public native StringMap<Object> getControllerInstance(String pageState);

  public native boolean isShowHiddenComponents();

  public native String getNodeEnv();

  public native boolean isEditable(PlatformContext platform, AbstractDataStore dataStore, Record record,
          Map<Object> md);

  public native void registerExitHandler(Object fn);

  public native Promise<Object> saveTransaction(PlatformContext platform, String transactionCode);

  public native Boolean isTransactionDirty(PlatformContext platform, String transactionCode);

  public native Boolean isTransactionBusy(String transactionCode, PlatformContext platform);

  public native List<String> getTransactionDataSources(PlatformContext platform, String transactionCode);

  public native Promise<Boolean> all(Promise[] promises);

  public native Promise<Object> collectAll(EventHandler<Object>[] handlers, String eventName, Object row);

  // Here date can be either string or date object.
  public native String formatDate(String date, String format);

  public native String getSysDate();

  public native String formatPrettyDate(String date, String format);

  public native Promise<Array<Object>> registerStates(Array<String> pageUids);

  public native Promise<Object> handleCatchError(Object reason);

  public native Double dateDiff(String from, String to, String mode);

  public native String dateAdd(String date, double count, String mode);

  public native String translateAction(String value);

  public native ReactPlatform reactPlatform();

  public native RestAPIRequest cloneRestAPIRequest(RestAPIRequest request);

  public native String getDateFormat(String dateFormat, boolean isDateTime);

  public native String stringToDate(String date, String format, boolean stringDate2);

  public native Promise<Object> processChildTriggers(StringMap<Object> props, String trigger);

  public native boolean checkFilterConfig(StringMap<Object> filterConfig, Object value);

}
