
package io.cloudio.client.utils;

import elemental2.promise.IThenable;
import elemental2.promise.Promise.CatchOnRejectedCallbackFn;
import io.cloudio.client.metadata.Platform;

public final class HandlePromiseRejection implements CatchOnRejectedCallbackFn<Object> {

  @Override
  public IThenable<Object> onInvoke(Object error) {
    Platform.get().handleError(error);
    return null;
  }

}
