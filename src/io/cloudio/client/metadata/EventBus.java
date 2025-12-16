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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import elemental2.promise.Promise;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class EventBus implements EventBusIface {

  Map<String, List<EventHandler<Object>>> handlers = new HashMap<>();

  public void addListener(String event, EventHandler<Object> listener) {
    List<EventHandler<Object>> list = handlers.get(event);
    if (list == null) {
      list = new ArrayList<>();
      handlers.put(event, list);
    } else if (list.contains(listener)) {
      return;
    }
    list.add(listener);
  }

  public void addListeners(EventHandler<Object> listener, String... events) {
    for (String event : events) {
      addListener(event, listener);
    }
  }

  public void destroy() {
    handlers.clear();
  }

  public void clearAllListeners(String event) {
    handlers.get(event).clear();
  }

  public void fire(String event, Object source) {
    List<EventHandler<Object>> list = handlers.get(event);
    if (list != null) {
      // other listeners can be removed/added during fire of a given listener..
      // hence take a snapshot
      ArrayList<EventHandler<Object>> snapshot = new ArrayList<>(list);
      for (EventHandler<Object> eventHandler : snapshot) {
        eventHandler.handleEvent(event, source);
      }
      snapshot.clear();
      snapshot = null;
    }
  }

  /*
   * will always resolve true or false. no rejection. Will return false if any
   * of the handler return false or promise that resolve false or rejects. Will
   * resolve true only if all handlers return any value other than false or
   * return a promise that resolves any value other than false io.all() takes
   * care of returning only boolean
   */
  public Promise<Boolean> fireAndWait(String event, Object source) {
    List<EventHandler<Object>> list = handlers.get(event);
    if (list != null) {
      ArrayList<Promise<Object>> promises = new ArrayList<>();
      ArrayList<EventHandler<Object>> snapshot = new ArrayList<>(list);
      for (EventHandler<Object> eventHandler : snapshot) {
        Object result = eventHandler.handleEvent(event, source);
        if (result instanceof Promise) {
          promises.add((Promise<Object>) result);
        } else if (result instanceof Boolean && !((boolean) result)) {
          return Promise.resolve(false);
        }
      }
      snapshot.clear();
      snapshot = null;
      if (promises.size() > 0) {
        Promise[] pomiseArray = promises.toArray(new Promise[promises.size()]);
        return IOReactAPI.getIO().all(pomiseArray);
      }
    }
    return Promise.resolve(true);
  }

  public Promise<Object> fireAndCollect(String event, Object source) {
    List<EventHandler<Object>> list = handlers.get(event);
    if (list != null) {
      return IOReactAPI.getIO().collectAll(list.toArray(new EventHandler[list.size()]), event, source);
    }
    return Promise.resolve(source);
  }

  public void removeListener(String event, EventHandler<Object> eventHandler) {
    List<EventHandler<Object>> list = handlers.get(event);
    if (list != null) {
      list.remove(eventHandler);
    }
  }

  public void removeListeners(EventHandler<Object> eventHandler, String... events) {
    for (String event : events) {
      removeListener(event, eventHandler);
    }
  }
  
  public Map<String, List<EventHandler<Object>>> getHandlers() {
    return handlers;
  }
  
}
