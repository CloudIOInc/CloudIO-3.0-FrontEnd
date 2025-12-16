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

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.event.shared.HandlerRegistration;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.Window.ClosingEvent;
import com.google.gwt.user.client.Window.ClosingHandler;

import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.metadata.Platform;

public class Index implements EntryPoint {

  HandlerRegistration exitHandler;

  public void onModuleLoad() {
    GWT.setUncaughtExceptionHandler(new GWT.UncaughtExceptionHandler() {
      @Override
      public void onUncaughtException(Throwable e) {
        String msg = e.getMessage();
        if (msg != null && (msg.startsWith("ResizeObserver loop") || msg.contains("[object CustomEvent] (undefined:undefined)"))) {
          // Issue is in Google Chrome since Chrome update 64, Doesn't seem to
          // have any effect on my UI. Hence ignoring it.
          // This issue usually occurs when third party plugins like grammerly
          // are used.
          // [object CustomEvent] (undefined:undefined) power bi error 
          // Displaying proper message in at component level
          return;
        } else {
          GWT.log("Uncaught Exception", e);
          Platform.get().showError("Uncaught Exception", msg);
        }

      }
    });

    exitHandler = Window.addWindowClosingHandler(new ClosingHandler() {
      @Override
      public void onWindowClosing(ClosingEvent event) {
        PlatformContext current = Platform.get().current();
        if (current != null) {
          current.clearAllPushNotificationSubscription();
        }
      }
    });
    onModuleLoadInternal();
  }

  public void onModuleLoadInternal() {
    Platform.get().start();
  }

}
