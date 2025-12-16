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
package io.cloudio.client.future;

import io.cloudio.client.future.Deferred.DeferredPromiseImpl;

import com.google.gwt.user.client.rpc.AsyncCallback;

/**
 * Utility class used to create promises for RPC services.
 * <pre>
 *        PromiseRPC<String> greeting = new PromiseRPC<String>();
 *        
 *        GreetingServiceAsync greetingService = GWT.create(GreetingService.class);
 *        greetingService.greetServer("hi", greeting);
 *        
 *        greeting.fail(new Function(){
 *          public void f() {
 *            Throwable error = arguments(0);
 *          }
 *        }).done(new Function(){
 *          public void f() {
 *            String response = arguments(0);
 *          }
 *        });
 * </pre>
 */
public class PromiseRPC<T> extends DeferredPromiseImpl implements AsyncCallback<T> {
  public void onFailure(Throwable caught) {
    dfd.reject(caught);
  }

  public void onSuccess(T result) {
    dfd.resolve(result);
  }
}
