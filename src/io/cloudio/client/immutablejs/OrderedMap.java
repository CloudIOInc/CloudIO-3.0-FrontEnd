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

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.data.Record;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = "Immutable")
public class OrderedMap<T> {
  @JsOverlay
  private static final String ITEM_ID = "itemId";
  @JsOverlay
  private static final String ITEM_TYPE = "itemType";
  @JsOverlay
  private static final String CHILDREN = "children";

  @JsOverlay
  public final List<OrderedMap<Object>> children() {
    if (!has("children")) {
      return null;
    }
    return (List<OrderedMap<Object>>) get(CHILDREN);
  }

  public OrderedMap() {
  }

  public OrderedMap(JsPlainObj json) {
  }

  public double size;

  public native <R extends OrderedMap<T>> R set(String key, T value);

  public native <R extends OrderedMap<T>> R merge(JsPlainObj value);

  @JsMethod(name = "merge")
  public native <R extends OrderedMap<T>> R mergeMap(StringMap<Object> value);

  public native <V extends T> V get(String key);

  public native Boolean equals(OrderedMap<T> map);

  public native Boolean has(String key);

  public native Boolean hasIn(List<Object> path);

  public native <R extends OrderedMap<T>> R setIn(List<Object> path, T value);

  public native <R extends OrderedMap<T>> R mergeIn(List<Object> path, JsPlainObj value);

  public native <R extends OrderedMap<T>> R deleteIn(List<Object> path);

  @JsMethod(name = "deleteIn")
  public native <R extends OrderedMap<T>> R deleteWithPath(Array<String> path);

  public native <R extends OrderedMap<T>> R delete(String key);

  @JsMethod(name = "getIn")
  public native <V extends T> V getWithPath(Array<String> path);

  @JsMethod(name = "setIn")
  public native <V extends T> V setWithPath(Array<String> path, Object value);

  public native <V extends T> V getIn(List<Object> path);

  public native void forEach(SideEffectCallback sideEffect);

  public native OrderedMap<T> filter(SideEffectCallback sideEffect);

  public native Object find(SideEffectCallback sideEffect);

  public native <R extends OrderedMap<T>> R withMutations(WithMutationsCallback<R> sideEffect);

  public native StringMap<T> toJS();

  @JsOverlay
  public final Boolean isIn(String key) {
    final List<Object> array = Immutable.List(JsArray.create(key.split("\\.")));
    if (!hasIn(array)) {
      return false;
    }
    return (Boolean) getIn(array);
  }

  @JsOverlay
  public final Boolean is(String key) {
    if (!has(key)) {
      return false;
    }
    return (Boolean) get(key);
  }

  @JsOverlay
  public static final OrderedMap<Object> create(JsPlainObj json) {
    return (OrderedMap<Object>) new OrderedMap(json);
  }

  public native List<Record> toList();

}
