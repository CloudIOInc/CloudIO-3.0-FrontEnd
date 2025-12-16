
package io.cloudio.client.data;

import io.cloudio.client.metadata.EventHandler;

public interface AbstractStoreIface {

  public void addListener(String event, EventHandler<Object> listener);

  public void addListeners(EventHandler<Object> listener, String... events);

  public void destroy();

  public void clearAllListeners(String event);

  public void fire(String event, Object source);

  public void removeListener(String event, EventHandler<Object> eventHandler);

  public void removeListeners(EventHandler<Object> eventHandler, String... events);
}
