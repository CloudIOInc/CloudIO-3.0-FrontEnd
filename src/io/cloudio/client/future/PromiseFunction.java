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

/**
 * Utility class used to create customized promises which can manipulate
 * the associated deferred object.
 * <pre>
 *    Promise doSomething = new PromiseFunction() {
 *      @Override
 *      public void f(Deferred dfd) {
 *        dfd.notify("hi");
 *        dfd.resolve("done");
 *      }
 *    };
 *    
 *    doSomething.progress(new Function() {
 *      public void f() {
 *        String hi = arguments(0);
 *      }
 *    }).done(new Function() {
 *      public void f() {
 *        String done = arguments(0);
 *      }
 *    });
 * </pre>
 */

public abstract class PromiseFunction extends DeferredPromiseImpl {
  public PromiseFunction() {
    f(dfd);
  }
  
  /**
   * This function is called once when the promise is created and the
   * new deferred is available.
   */
  public abstract void f(Deferred dfd);
}
