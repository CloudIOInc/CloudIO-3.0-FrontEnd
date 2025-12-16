
package io.cloudio.client.notification;

import gwt.interop.utils.shared.collections.Array;
import io.cloudio.client.metadata.EventHandler;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.utils.IOCommonUtils;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class PushNotificationHandler {
  private Array<String> attributes;
  private String context;
  private EventHandler handler;
  private String subscriptionUid = null;
  private boolean notifyOthers;
  Platform platform;
  boolean unsubscribed = false;

  public PushNotificationHandler(Platform platform, String context, EventHandler handler,
          Array<String> attributes, boolean notifyOthers) {
    this.setContext(context);
    this.setHandler(handler);
    this.setAttributes(attributes);
    this.notifyOthers = notifyOthers;
    this.platform = platform;
  }

  public boolean compareWith(String context, Array<String> attributes2) {

    if (!IOCommonUtils.isEqual(getContext(), context)) {
      return false;
    }
    int maxLenght = 0;
    if (getAttributes() != null) {
      maxLenght = getAttributes().getLength();
    }

    if (attributes2 != null && attributes2.getLength() > maxLenght) {
      maxLenght = attributes2.getLength();
    }

    for (int i = 0; i < maxLenght; i++) {
      String val1 = null;
      String val2 = null;

      if (getAttributes() != null && getAttributes().getLength() > i) {
        val1 = getAttributes().get(i);
      }

      if (attributes2 != null && attributes2.getLength() > i) {
        val2 = attributes2.get(i);
      }
      if (!IOCommonUtils.isEqual(val1, val2)) {
        return false;
      }
    }

    return true;

  }

  public Array<String> getAttributes() {
    return attributes;
  }

  public String getContext() {
    return context;
  }

  public EventHandler getHandler() {
    return handler;
  }

  public String getSubscriptionUid() {
    return subscriptionUid;
  }

  public void setAttributes(Array<String> attributes) {
    this.attributes = attributes;
  }

  public void setContext(String context) {
    this.context = context;
  }

  public void setHandler(EventHandler handler) {
    this.handler = handler;
  }

  public void setSubscriptionUid(String subscriptionUid) {
    this.subscriptionUid = subscriptionUid;
    if (this.unsubscribed) {
      platform.unsubscribePushNotificationHandler(this);
    }
  }

  public boolean isNotifyOthers() {
    return notifyOthers;
  }

  public void setNotifyOthers(boolean notifyOthers) {
    this.notifyOthers = notifyOthers;
  }

  public void unsubscribe() {
    unsubscribed = true;
    if (this.subscriptionUid != null) {
      platform.unsubscribePushNotificationHandler(this);
    }
  }

}