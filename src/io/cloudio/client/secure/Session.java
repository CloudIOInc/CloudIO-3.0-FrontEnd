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

package io.cloudio.client.secure;

import java.util.Date;

import com.google.gwt.i18n.client.Dictionary;
import com.google.gwt.i18n.client.LocaleInfo;
import com.google.gwt.storage.client.Storage;
import com.google.gwt.user.client.Cookies;
import com.google.gwt.user.client.Window;

import elemental2.core.JsObject;
import elemental2.dom.DomGlobal;
import elemental2.dom.RequestInit;
import elemental2.promise.IThenable;
import elemental2.promise.IThenable.ThenOnFulfilledCallbackFn;
import elemental2.promise.Promise;
import gwt.interop.utils.client.JSON;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.Console;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.utils.GWTBase64Utils;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

@JsType(namespace = JsPackage.GLOBAL, name = "Object")
public class Session {
  private static final String SUB_DOMAIN = "SD";
  private static final String REDIRECT_URL_KEY = "_REDIRECT_URL";
  String url = null;
  JsObject session;
  private boolean dictionaryConsumed = false;
  private static Session me = new Session();
  final static int COOKIE_EXPIRTY = (1000 * 60 * 60 * 24 * 7);

  public static Session get() {
    return me;
  }

  public Promise<Boolean> isValid() {
    ensureSessionData();
    return Promise.resolve(session != null && JsHelper.hasProperty(session, "sessionId"));
  }

  public String getSessionId() {
    ensureSessionData();
    return session != null ? JsHelper.getObjectProperty(session, "sessionId") : null;
  }

  public String getLocale() {
    ensureSessionData();
    return session != null ? JsHelper.getObjectProperty(session, "localeName") : null;
  }

  private void ensureSessionData() {
    if (session == null) {
      getSerializedUserSession();
      if (session == null) {
        final Storage storage = Storage.getLocalStorageIfSupported();
        if (storage != null) {
          String sessionStr = storage.getItem(getSessionKey());
          if (sessionStr != null) {
            session = JSON.parse(sessionStr);
          }
        }
      }
      if (session != null) {
        loadProfilesAndAccessFromSession();
      }
    }
  }

  private void loadProfilesAndAccessFromSession() {
    JsPlainObj profiles = JsHelper.getObjectProperty(session, "valueMap");
    Platform.get().loadProfiles(profiles);

    JsPlainObj accesses = JsHelper.getObjectProperty(session, "accessMap");
    Platform.get().loadAccesses(accesses);
  }

  public JsObject getSessionData() {
    ensureSessionData();
    return session;
  }

  public boolean isDeveloper() {
    Boolean b = (Boolean) JsHelper.getObjectProperty(session, "developer");
    return b == null ? false : b.booleanValue();
  }

  public <T extends Object> T getValue(String attr) {
    ensureSessionData();
    return session == null ? null : JsHelper.getObjectProperty(session, attr);
  }

  public void setRoleCode(String value) {
    if (session != null) {
      JsHelper.setObjectProperty(session, "roleCode", value);
    }
  }

  public void removeRedirectURL() {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      String subDomain = (String) Platform.get().getProfileValue(SUB_DOMAIN);
      storage.removeItem(subDomain + REDIRECT_URL_KEY);
    }
  }

  public void setRedirectURL() {
    final Storage storage = Storage.getLocalStorageIfSupported();
    String val = getValue("redirectURL");
    if (storage != null && val != null) {
      String subDomain = (String) Platform.get().getProfileValue(SUB_DOMAIN);
      storage.setItem(SUB_DOMAIN, subDomain);
      storage.setItem(subDomain + REDIRECT_URL_KEY, val);
    } else {
      String subDomain = (String) Platform.get().getProfileValue(SUB_DOMAIN);
      storage.removeItem(SUB_DOMAIN);
      storage.removeItem(subDomain + REDIRECT_URL_KEY);

    }
  }

  public String getRedirectURL() {
    String val = getValue("redirectURL");
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (val == null && storage != null) {
      String subDomain = Platform.get().getSubDomainParamValue();
      if (subDomain == null || subDomain.trim().isEmpty()) {
        subDomain = storage.getItem(SUB_DOMAIN);
      }
      val = storage.getItem(subDomain + REDIRECT_URL_KEY);
    }
    return val;
  }

  public String getRoleCode() {
    return getValue("roleCode");
  }

  public String getUrl() {
    return Platform.get().getUrl();
  }

  public String getAPIUrl(String api, Object... params) {
    return Platform.get().getAPIUrl(api, params);
  }

  private void getSerializedUserSession() {
    if (session != null || dictionaryConsumed) {
      return;
    }
    try {
      Dictionary info = null;
      try {
        info = Dictionary.getDictionary("rad__");
      } catch (Exception e) {
        // ignore me
      }
      if (info != null) {
        String serialized = info.get("s");
        if (serialized != null && serialized.trim().length() > 0) {
          serialized = GWTBase64Utils.decode(serialized);
          session = JSON.parse(serialized);
          initFromSession();
        }
        dictionaryConsumed = true;
      }
    } catch (Throwable e) {
      Console.error(e);
    }
  }

  public void updateLocale(String localeName) {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (session != null && storage != null) {
      JsHelper.setObjectProperty(session, "languageCode", localeName);
      JsHelper.setObjectProperty(session, "localeName", localeName);
      storage.setItem(getSessionKey(), JSON.stringify(session, null, 0));
    }
  }

  public void removeSession() {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      removeRedirectURL();
      storage.removeItem(getSessionKey());
      storage.removeItem("last-action-" + getSessionKey());
      storage.removeItem("io-cache-" + getSessionKey());
    }
    String cookieName = (String) getValue("cookieName");
    if (cookieName != null) {
      Cookies.removeCookie(LocaleInfo.getLocaleCookieName());
      Cookies.removeCookie(cookieName, "/");
    }
    session = null;
  }

  public Promise<JsObject> signOut() {
    return this.silentSignOut().then((response) -> {
      if (response.hasOwnProperty("redirectURL")) {
        Window.Location.replace(JsHelper.getObjectProperty(response, "redirectURL"));
      } else {
        Window.Location.reload();
      }
      return Promise.resolve(response);
    });
  }

  public Promise<JsObject> silentSignOut() {
    if ("test".equals(IOReactAPI.getIO().getNodeEnv())) {
      JsObject s = new JsObject();
      return Promise.resolve(s);
    }

    StringMap<String> data = JsStringMap.create();
    data.put("sessionId", getSessionId());
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(data, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    ThenOnFulfilledCallbackFn<JsObject, JsObject> onFulfilled = new ThenOnFulfilledCallbackFn<JsObject, JsObject>() {
      @Override
      public IThenable<JsObject> onInvoke(JsObject response) {
        removeSession();
        return Promise.resolve(response);
      }
    };
    return DomGlobal.fetch(this.getAPIUrl("api/signoff"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(json -> Promise.resolve((JsObject) json))
            .then(onFulfilled);
  }

  public Promise<JsObject> validateSessionFull() {

    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    Object data = JsHelper.createObject();
    JsHelper.setObjectProperty(data, "sessionId", getSessionId());
    requestInit.setBody(JSON.stringify(data, null, 0));

    ThenOnFulfilledCallbackFn<JsObject, JsObject> updateLocalStorage = new ThenOnFulfilledCallbackFn<JsObject, JsObject>() {
      @Override
      public IThenable<JsObject> onInvoke(JsObject response) {
        String error = JsHelper.getObjectProperty(response, "$error");
        if (error != null) {
          return Promise.resolve(response);
        }
        String _j = JsHelper.getObjectProperty(response, "_j");
        JsObject _jo = JSON.parse(GWTBase64Utils.decode(_j));
        session = JsHelper.getObjectProperty(_jo, "session");
        initFromSession();
        return Promise.resolve(response);
      }
    };
    return DomGlobal.fetch(this.getAPIUrl("api/validateSessionFull"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(sessionDataAsJson -> Promise.resolve((JsObject) sessionDataAsJson)).then(updateLocalStorage);
  }

  public Promise<JsObject> signIn(String username, String password, String timezone) {

    if ("test".equals(IOReactAPI.getIO().getNodeEnv())) {
      JsObject s = new JsObject();
      JsHelper.setObjectProperty(s, "userName", "$JEST");
      JsHelper.setObjectProperty(s, "userId", 999999999d);
      JsHelper.setObjectProperty(s, "orgId", 999999999d);
      JsHelper.setObjectProperty(s, "sessionId", "$JEST_SessionID");
      JsHelper.setObjectProperty(s, "roleCode", "$JEST_ROLE");
      session = s;
      return Promise.resolve(s);
    }

    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    Object data = JsHelper.createObject();
    JsHelper.setObjectProperty(data, "_u", GWTBase64Utils.encode(username));
    JsHelper.setObjectProperty(data, "_p", GWTBase64Utils.encode(password));
    JsHelper.setObjectProperty(data, "_us", "Y");
    Date now = new Date();
    JsHelper.setObjectProperty(data, "tz", timezone);
    JsHelper.setObjectProperty(data, "clientType", "REACT");
    requestInit.setBody(JSON.stringify(data, null, 0));

    ThenOnFulfilledCallbackFn<JsObject, JsObject> onFulfilled = new ThenOnFulfilledCallbackFn<JsObject, JsObject>() {
      @Override
      public IThenable<JsObject> onInvoke(JsObject response) {
        String error = JsHelper.getObjectProperty(response, "$error");
        if (error != null) {
          return Promise.resolve(response);
        }
        String _j = JsHelper.getObjectProperty(response, "_j");
        session = JSON.parse(GWTBase64Utils.decode(_j));
        initFromSession();
        return Promise.resolve(response);
      }
    };
    return DomGlobal.fetch(this.getAPIUrl("api/signin"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(json -> Promise.resolve((JsObject) json))
            .then(onFulfilled);
  }

  public void setLocaleCookie() {
    Object locale = JsHelper.getObjectProperty(session, "localeName");
    if (locale != null) {
      String localeName = locale.toString();
      // if (localeName.indexOf("_") != -1) {
      // localeName = localeName.substring(0, localeName.indexOf("_"));
      // }
      LocaleManager.get().onLanguageChange(localeName, false);
    }
  }

  public void setSessionCookie() {
    String cookieName = (String) getValue("cookieName");
    String sid = getSessionId();
    if (sid == null || "".equals(sid)) {
      Cookies.removeCookie(cookieName, "/");
    } else {
      Cookies.setCookie(cookieName, sid, new Date(new Date().getTime() + COOKIE_EXPIRTY), null, "/", false);
    }
  }

  public Promise<Object> validateSession() {
    String sessionId = getSessionId();
    JsPlainObj data = JsPlainObj.$jsPlainObj("sessionId", sessionId);
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(data, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);

    return DomGlobal.fetch(this.getAPIUrl("api/validateSession"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(json -> {
      JsObject result = (JsObject) json;
      String property = JsHelper.getObjectProperty(result, "valid");
      if (!"Y".equals(property)) {
        String redirectURL = getRedirectURL();
        if (redirectURL != null && redirectURL.trim().length() > 0) {
          Window.Location.replace(redirectURL);
        } else {
          IOReactAPI.getIO().getStateService().go("login", null);
        }
        return Promise.reject("Invalid Session");
      }
      return Promise.resolve(result);
    });
  }

  public Promise<JsObject> resetPassword(JsObject data) {
    JsPropertyMap headers = JsPropertyMap.of("Content-Type", "application/json;charset=utf-8");
    RequestInit requestInit = JsHelper.createRequestInit();
    requestInit.setBody(JSON.stringify(data, null, 0));
    requestInit.setMethod("POST");
    requestInit.setHeaders(headers);
    ThenOnFulfilledCallbackFn<JsObject, JsObject> onFulfilled = new ThenOnFulfilledCallbackFn<JsObject, JsObject>() {
      @Override
      public IThenable<JsObject> onInvoke(JsObject response) {
        return Promise.resolve(response);
      }
    };
    return DomGlobal.fetch(this.getAPIUrl("api/resetPassword"), requestInit).then(response -> {
      if (response.status == 200) {
        return response.json();
      } else {
        return Promise.reject(response);
      }
    }).then(json -> Promise.resolve((JsObject) json))
            .then(onFulfilled);
  }

  public String getSessionKey() {
    String s = "session";
    String urlParam = Window.Location.getParameter("url");
    if (urlParam != null && urlParam.trim().length() > 0) {
      String qs = Window.Location.getQueryString();
      if (qs != null && qs.trim().length() > 0) {
        s += qs;
      }
    } else {
      String sdParam = Window.Location.getParameter("a");
      if (sdParam != null && sdParam.trim().length() > 0) {
        s += "?a=" + sdParam;
      }
    }
    return s;
  }

  public void initFromSession() {
    if (session != null) {
      loadProfilesAndAccessFromSession();
      setLocaleCookie();
      setRedirectURL();
      final Storage storage = Storage.getLocalStorageIfSupported();
      if (storage != null) storage.setItem(getSessionKey(), JSON.stringify(session, null, 0));
    }
  }

  public Promise<Object> preSignOut() {
    // #4793 Fix. Do not use PlatformContext, since io context is not available
    // for transient pages like ExamineRecentSQL,PlatformStatus etc.,
    Platform platform = Platform.get();
    return platform.clearAllPushNotificationSubscription();
  }

}
