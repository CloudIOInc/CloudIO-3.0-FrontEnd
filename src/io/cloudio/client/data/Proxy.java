
package io.cloudio.client.data;

import elemental2.promise.Promise;
import jsinterop.annotations.JsFunction;

@JsFunction
public interface Proxy {
  Promise<Object> execute(RestAPIRequest request, boolean force, QueryContext queryContext);
}
