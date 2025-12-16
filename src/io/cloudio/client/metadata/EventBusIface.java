
package io.cloudio.client.metadata;

import elemental2.promise.Promise;

public interface EventBusIface {

  public void addListener(String event, EventHandler<Object> listener);

  public void addListeners(EventHandler<Object> listener, String... events);

  public void destroy();

  public void clearAllListeners(String event);

  public void fire(String event, Object source);

  public Promise<Boolean> fireAndWait(String event, Object source);

  public Promise<Object> fireAndCollect(String event, Object source);

  public void removeListener(String event, EventHandler<Object> eventHandler);

  public void removeListeners(EventHandler<Object> eventHandler, String... events);
}
