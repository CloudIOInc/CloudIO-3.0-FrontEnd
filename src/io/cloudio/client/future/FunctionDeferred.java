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

import io.cloudio.client.future.Promise.Deferred;

/**
 * Utility class used to create customized functions with a deferred 
 * execution in pipelined processes.
 * 
 * They have access to the associated deferred object via a method which
 * will be called only in the case the previous promise is resolved
 *
 * <pre>
 *    Promise doSomething = new PromiseFunction() {
 *      @Override
 *      public void f(Deferred dfd) {
 *        dfd.notify("hi");
 *        dfd.resolve("done");
 *      }
 *    };
 *    
 *    doSomething.then(new FunctionDeferred() {
 *      public void f(Deferred dfd) {
 *        dfd.resolve("deferred " + arguments(0));
 *      }
 *    });
 * </pre>
 */

public abstract class FunctionDeferred extends Function {
  
  protected Deferred dfd;
  public Function resolve, reject;
  
  /**
   * This function is called once the the previous promise in the
   * pipe is resolved, and the new created deferred is available.
   * 
   * You have to override it, and resolve the new promise
   */
  protected abstract void f(Deferred dfd);
  
  /**
   * This function is called when the previous promise in the pipe
   * is resolved. 
   */
  public final Object func(Object... args) {
    return new PromiseFunction() {
      public void f(Deferred dfd) {
        FunctionDeferred.this.resolve = resolve;
        FunctionDeferred.this.reject = reject;
        FunctionDeferred.this.dfd = dfd;
        FunctionDeferred.this.f(dfd);
      }
    };
  }

}
