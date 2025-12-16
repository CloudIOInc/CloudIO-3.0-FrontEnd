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

import gwt.interop.utils.client.JSON;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "Immutable")
public class List<V> {

  public double size;

  public native List<V> set(double index, V value);

  public native V get(double index);

  public native V last();

  public native List<V> pop();

  public native List<V> push(V value);

  public native <X> List<X> map(MapCallback<Integer, V, X> callback);

  public native Array<V> toJSON();

  public native Array<StringMap<Object>> toJS();

  public native List<V> insert(double index, V value);

  public native double indexOf(V value);

  public native List<V> delete(double index);

  public native boolean forEach(ListForEachCallback<V> sideEffect);

  public native List<V> filter(ListForEachCallback<V> sideEffect);

  public native List<V> sort(ListSortCallback<V> sideEffect);

  public native List<V> reverse();

  public native V find(ListForEachCallback<V> sideEffect);

  public native List<V> merge(List<V> path);

  public native <R> R reduce(ListReducerCallback<R, V> listReducerCallback, R initialReduction);

  /**
   * Returns a new Collection of the same type which excludes the first amount
   * entries from this Collection.
   * 
   * @param amount
   * @return
   */
  public native List<V> skip(double amount);

  public native List<V> take(double amount);

  public native List<V> concat(List<V> other);

  public native boolean equals(List<V> other);

  @JsOverlay
  public final String toString() {
    return (String) JSON.stringify(toJS(), null, 0);
  }

  public native <R extends List<V>> R withMutations(WithMutationsCallback<R> sideEffect);

  public native <X> Array<X> toArray();

  public native List<V> slice(Double begin, Double end);
}
