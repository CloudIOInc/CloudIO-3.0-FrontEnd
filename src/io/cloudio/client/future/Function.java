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

import com.google.gwt.core.client.JavaScriptObject;
import com.google.gwt.dom.client.Element;
import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.ui.Widget;

/**
 * Extend this class to implement functions callbacks.
 */

public abstract class Function {

  private com.google.gwt.dom.client.Element element = null;
  private Event event = null;
  private int index = -1;
  protected Object[] arguments = new Object[0];

  /**
   * Utility method to get a string representation with the content of the
   * arguments array. It recursively visits arrays and inspect object to print
   * an appropriate representation of them. It is very useful to debug arguments
   * passed in nested promises. It is protected so as it can be used in Inner
   * functions. Output example:
   * 
   * <pre>
   * [0](com.google.gwt.query.client.plugins.QueuePlugin) <div>a1</div><div>a2</div>
   * [1](com.google.gwt.query.client.plugins.QueuePlugin) <div>a1</div><div>a2</div>
   * [2](java.lang.String) Foo
   * [3](JSO) {"bar":"foo"}
   * </pre>
   */
  protected String dumpArguments() {
    return dumpArguments(arguments, "\n");
  }

  private String dumpArguments(Object[] arguments, String sep) {
    StringBuilder b = new StringBuilder();
    for (int i = 0, l = arguments.length; i < l; i++) {
      b.append("[").append(i).append("]");
      Object o = arguments[i];
      if (o == null) {
        b.append(" null");
      } else if (o.getClass().isArray()) {
        b.append(dumpArguments((Object[]) o, sep + "   "));
      } else {
        b.append("(").append(o.getClass().getName()).append(") ").append(o);
      }
      if (i < l - 1)
        b.append(sep);
    }
    return b.toString();
  }

  public <T extends com.google.gwt.dom.client.Element> T getElement() {
    return element.<T>cast();
  }

  public <T extends com.google.gwt.dom.client.Element> Function setElement(T e) {
    element = e;
    return this;
  }

  public Function setEvent(Event e) {
    event = e;
    element = e != null ? e.getCurrentEventTarget().<com.google.gwt.dom.client.Element>cast() : null;
    return this;
  }

  public Event getEvent() {
    return event;
  }

  public Function setIndex(int i) {
    index = i;
    return this;
  }

  public Object[] getArguments() {
    return arguments;
  }

  /**
   * Set the list of arguments to be passed to the function
   */
  public Function setArguments(Object... arguments) {
    this.arguments = arguments;
    return this;
  }

  /**
   * Utility method for safety getting a JavaScriptObject present at a certain
   * position in the list of arguments composed by arrays.
   */
  @SuppressWarnings("unchecked")
  public <T extends JavaScriptObject> T getArgumentJSO(int argIdx, int pos) {
    return (T) getArgument(argIdx, pos, JavaScriptObject.class);
  }

  /**
   * Utility method for safety getting a JavaScriptObject present at a certain
   * position in the list of arguments.
   */
  public <T extends JavaScriptObject> T getArgumentJSO(int idx) {
    return getArgumentJSO(-1, idx);
  }

  /**
   * Utility method for safety getting an array present at a certain position in
   * the list of arguments. Useful for Deferred chains where result of each
   * resolved promise is set as an array in the arguments list. Always returns
   * an array.
   */
  public Object[] getArgumentArray(int idx) {
    Object o = idx < 0 ? arguments : getArgument(idx);
    if (o != null) {
      return o.getClass().isArray() ? (Object[]) o : new Object[] { o };
    } else if (idx == 0) {
      return arguments;
    }
    return new Object[0];
  }

  /**
   * Return the argument in the position idx or null if it doesn't exist. Note:
   * if the return type doesn't match the object, you will get a casting
   * exception.
   */
  public <T> T getArgument(int idx) {
    return getArgument(-1, idx, null);
  }

  /**
   * Convenience alias for the getArguments(idx) method thought just to make
   * gQuery code look closed to jQuery.
   */
  public <T> T arguments(int idx) {
    return getArgument(idx);
  }

  /**
   * Convenience alias for the getArguments(argIdx, pos) method;
   */
  public <T> T arguments(int argIdx, int pos) {
    return getArgument(argIdx, pos);
  }

  /**
   * Safety return the argument in the position idx. If the element class is not
   * of the requested type it returns null and you don't get casting exeption.
   */
  public <T> T getArgument(int argIdx, int pos) {
    return getArgument(argIdx, pos, null);
  }

  /**
   * Safety return the argument in the position idx. If the element class is not
   * of the requested type it returns null and you don't get casting exeption.
   */
  public <T> T getArgument(int idx, Class<? extends T> type) {
    return getArgument(-1, idx, type);
  }

  /**
   * Utility method for safety getting an object present at a certain position
   * in the list of arguments composed by arrays. Useful for Deferred chains
   * where result of each resolved promise is set as an array in the arguments
   * list. When the object found in the array doesn't match the type required it
   * returns a null. Note: If type is null, we don't check the class of the
   * object found andd you could eventually get a casting exception.
   */
  @SuppressWarnings("unchecked")
  public <T> T getArgument(int argIdx, int pos, Class<? extends T> type) {
    Object[] objs = getArgumentArray(argIdx);
    Object o = objs.length > pos ? objs[pos] : null;
    if (o != null && (
    // When type is null we don't safety check
    type == null ||
    // The object is an instance of the type requested
            o.getClass() == type ||
            // Overlay types
            type == JavaScriptObject.class && o instanceof JavaScriptObject)) {
      return (T) o;
    }
    return null;
  }

  /**
   * Override this to define a function which does not need any parameter.
   */
  public void f() {
    throw new RuntimeException("You have to override the adequate method to handle "
            + "this action, or you have to override 'public void f()' to avoid this error");
  }

  /**
   * Override this for GQuery methods which take a callback, but do not expect a
   * return value, apply to a single widget. NOTE: If your query has non-widget
   * elements you might need to override 'public void f()' or 'public void
   * f(Element e)' to handle these elements and avoid a runtime exception.
   */
  public void f(Element ele) {
    f((JavaScriptObject) ele);
  }

  public void f(Widget w) {
    f((Object) w);
  }

  public void f(String value) {
    f((Object) value);
  }

  public void f(Object o) {
    // System.out.println("Function.f not implemented! ");
    f();
  }

  public void f(Throwable ex) {
    f((Exception) ex);
  }

  public void f(Exception ex) {
    f((Object) ex);
  }

  public void f(JavaScriptObject jso) {
    f((Object) jso);
  }

  public Object f(Object... args) {
    if (args.length == 1) {
      if (args[0] instanceof Throwable) {
        f((Throwable) args[0]);
      } else if (args[0] instanceof Exception) {
        f((Exception) args[0]);
      } else if (args[0] instanceof Element) {
        f((Element) args[0]);
      } else if (args[0] instanceof JavaScriptObject) {
        f((JavaScriptObject) args[0]);
      } else if (args[0] instanceof String) {
        f((String) args[0]);
      } else {
        f(args[0]);
      }
    } else {
      f();
    }
    return true;
  }

}
