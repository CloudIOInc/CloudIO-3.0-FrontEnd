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

public abstract class PromiseRenderer<T, V> extends DeferredPromiseImpl {

	public abstract void render(T itemData);

	public void fail(Throwable caught) {
		// ErrorHandler.showError("Unexpected Error", caught);
		dfd.reject(caught);
	}

	public void done(V result) {
		dfd.resolve(result);
	}
}
