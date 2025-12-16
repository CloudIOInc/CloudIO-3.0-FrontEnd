
package io.cloudio.client.expression.functions;

import java.util.List;

import elemental2.promise.IThenable;
import elemental2.promise.Promise;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.data.AbstractJSONStore;
import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;
import io.cloudio.client.metadata.IOReactAPI;

public class UserInfo extends Function<Object, Object> {

  public UserInfo() {
    super("UserInfo", 2, 2);
  }

  @SuppressWarnings("unchecked")
  private StringMap<Object> getTestCaseData() {
    return (StringMap<Object>) JsPlainObj.$jsPlainObj("userName", "testUser99999", "displayName", "test User 99999",
            "emailAddress", "test@mail.com");
  }

  @Override
  public Object eval(final List<Object> parameters, IContext context) {
    String attr = (String) parameters.get(1);
    Double userid = (Double) parameters.get(0);
    if (userid == null) {
      return null;
    }
    if ("test".equals(IOReactAPI.getIO().getNodeEnv())) {
      if (attr != null && "all".equals(attr) && userid == 99999999) {
        return getTestCaseData();
      }
    }
    StringMap<Object> userInfo = context.getPlatformContext().getUserInfo(userid);
    if (userInfo != null) {
      if ("all".equals(attr)) {
        return Promise.resolve(userInfo);
      } else {
        return Promise.resolve(userInfo.get(attr));
      }
    } else {
      AbstractJSONStore store = context.getPlatformContext().createJSONStore("RaUsers", "$RaUsersInfo");
      store.disableMask = true;
      store.cacheResults = true;
      store.request.limit = 1;
      store.doNotMonitorQueryRequest = true;
      store.request.data.set("userId", userid);
      // Fix for firefox and safari
      IThenable<Object> promise = store.query().then((Object r) -> {
        Object value = null;
        Array<StringMap<Object>> data = (Array<StringMap<Object>>) r;
        if (data.getLength() > 0) {
          StringMap<Object> row2 = data.get(0);
          context.getPlatformContext().cacheUserInfo(userid, row2);
          if ("all".equals(attr)) {
            value = row2;
          } else {
            value = row2.get(attr);
          }
        }
        return Promise.resolve(value);
      });
      return Promise.resolve(promise);
    }
  }
}
