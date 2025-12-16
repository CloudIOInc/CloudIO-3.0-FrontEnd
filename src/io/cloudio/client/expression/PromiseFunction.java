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
package io.cloudio.client.expression;

import io.cloudio.client.future.Promise;
import jsinterop.annotations.JsConstructor;




public abstract class PromiseFunction<T> extends Function<T, Promise> {

	@JsConstructor
	public PromiseFunction(String name, int minParams, int maxParams) {
		super(name, minParams, maxParams);
	}

	
	public PromiseFunction(String name, int numParams) {
		this(name, numParams, numParams);
	}


}