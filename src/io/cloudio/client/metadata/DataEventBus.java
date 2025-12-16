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

package io.cloudio.client.metadata;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.cloudio.client.Console;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class DataEventBus<T extends Object> {

  Map<String, List<EventHandler<T>>> handlers = new HashMap<>();
  Map<String, T> data = new HashMap<>();
  boolean isDispatching = false;

  public void printStatus() {
    for (String key : data.keySet()) {
      Console.log(key, new Double(handlers.get(key).size()));
    }
  }

  public Set<String> keySet() {
    return data.keySet();
  }

  public boolean isEmpty() {
    return data.isEmpty();
  }

  public Collection<T> values() {
    if (data.isEmpty()) {
      return null;
    }
    return data.values();
  }

  public void subscribe(
          String name,
          EventHandler<T> listener) {
    if (listener == null || name == null) {
      return;
    }
    List<EventHandler<T>> list = handlers.get(name);
    if (list == null) {
      list = new ArrayList<>();
      handlers.put(name, list);
    } else if (list.contains(listener)) {
      return;
    }
    list.add(listener);
    T value = data.get(name);
    if (value != null) {
      isDispatching = true;
      try {
        listener.handleEvent(name, value);
      } catch (Exception e) {
        Console.error("Error while executing eventHandler.subscribe for " + name, e);
      }
      isDispatching = false;
    }
  }

  public void subscribeAll(
          EventHandler<T> listener, String... names) {
    for (String name : names) {
      subscribe(name, listener);
    }
  }

  public void destroy() {
    handlers.clear();
  }

  public void clearAllListeners(String event) {
    handlers.get(event).clear();
  }

  @JsIgnore
  public void put(String name, T source) {
    this.put(name, source, false);
  }

  public void put(String name, T source, boolean forceUpdate) {
    if (name == null || (!forceUpdate && data.get(name) == source)) {
      return;
    }
    data.put(name, source);
    List<EventHandler<T>> list = handlers.get(name);
    if (list != null) {
      isDispatching = true;
      for (EventHandler<T> eventHandler : new ArrayList<EventHandler<T>>(list)) {
        try {
          eventHandler.handleEvent(name, source);
        } catch (Exception e) {
          Console.error("Error while executing eventHandler.put for " + name, e);
        }
      }
      isDispatching = false;
    }
  }

  public T get(String name) {
    return data.get(name);
  }

  public void clearData() {
    String[] keys = new String[data.size()];
    keys = data.keySet().toArray(keys);
    for (String key : keys) {
      this.remove(key);
    }
  }

  public void remove(String name) {
    if (!data.containsKey(name)) {
      return;
    }
    data.remove(name);
    List<EventHandler<T>> list = handlers.get(name);
    if (list != null) {
      isDispatching = true;
      for (EventHandler<T> eventHandler : new ArrayList<EventHandler<T>>(list)) {
        try {
          eventHandler.handleEvent(name, null);
        } catch (Exception e) {
          Console.error("Error while executing eventHandler.remove for " + name, e);
        }
      }
      isDispatching = false;
    }
  }

  public void unsubscribe(String event, EventHandler<T> eventHandler) {
    if (isDispatching) {
      // Console.warn("Unsubscribing " + event + " while dispatching events");
    }
    if (eventHandler == null) {
      return;
    }
    List<EventHandler<T>> list = handlers.get(event);
    if (list != null) {
      list.remove(eventHandler);
    }
  }

  public void unsubscribeAll(EventHandler<T> eventHandler, String... events) {
    for (String event : events) {
      unsubscribe(event, eventHandler);
    }
  }

}
