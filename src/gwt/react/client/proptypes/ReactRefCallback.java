package gwt.react.client.proptypes;

import jsinterop.annotations.JsFunction;

@JsFunction
public interface ReactRefCallback<T> {
  void passRef(T refElement);
}
