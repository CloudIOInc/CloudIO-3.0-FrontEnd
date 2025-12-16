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

import static io.cloudio.client.metadata.records.MetaProps.itemId;

import java.util.HashMap;

import com.google.gwt.animation.client.AnimationScheduler;
import com.google.gwt.animation.client.AnimationScheduler.AnimationCallback;
import com.google.gwt.animation.client.AnimationScheduler.AnimationHandle;
import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.client.Document;
import com.google.gwt.dom.client.Element;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.event.logical.shared.ResizeEvent;
import com.google.gwt.event.logical.shared.ResizeHandler;
import com.google.gwt.event.shared.HandlerRegistration;
import com.google.gwt.i18n.client.Dictionary;
import com.google.gwt.i18n.client.NumberFormat;
import com.google.gwt.storage.client.Storage;
import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.Event.NativePreviewEvent;
import com.google.gwt.user.client.Event.NativePreviewHandler;
import com.google.gwt.user.client.History;
import com.google.gwt.user.client.Window;

import elemental2.core.Error;
import elemental2.core.JsObject;
import elemental2.promise.Promise;
import gwt.interop.utils.client.JSON;
import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import gwt.react.client.api.React;
import gwt.react.client.components.StatelessComponent;
import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.Console;
import io.cloudio.client.context.IOContext;
import io.cloudio.client.context.IOPage;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.AbstractJSONStore;
import io.cloudio.client.data.InternetService;
import io.cloudio.client.data.ReadonlyRecord;
import io.cloudio.client.data.Record;
import io.cloudio.client.data.RestAPIRequest;
import io.cloudio.client.expression.ExpressionEngine;
import io.cloudio.client.expression.ExpressionException;
import io.cloudio.client.expression.Function;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.MetadataStore;
import io.cloudio.client.immutablejs.StoreHelper;
import io.cloudio.client.immutablejs.WithMutationsCallback;
import io.cloudio.client.metadata.records.MetaUtil;
import io.cloudio.client.notification.PushNotificationHandler;
import io.cloudio.client.secure.LocaleManager;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.GWTBase64Utils;
import io.cloudio.client.utils.HotKeys;
import io.cloudio.client.utils.PopupUtility;
import io.cloudio.client.utils.StringUtil;
import io.cloudio.client.utils.TwilUtils;
import io.cloudio.shared.IOException;
import javaemul.internal.JsUtils;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class Platform {
  private static final String DEFAULT_DATE_FORMAT_KEY = "defaultDateFormat";
  private static final String USER_DATE_FORMAT = "USER_DATE_FORMAT";
  private static final String USER_TIME_FORMAT = "USER_TIME_FORMAT";
  private static final String USER_TIMEZONE = "USER_TIMEZONE";
  private static final String TEL_COLON = "tel:";
  private static final String MAILTO_COLON = "mailto:";
  private static final String HTTPS_COLON = "https:";
  private static final String HTTP_COLON = "http:";
  private static final String HIDE_HEADER = "_hh";
  private static final String PREFERENCE_CACHE = "Preference";
  private static final String DEBUG_CACHE = "debug";
  private static AnimationHandle animationHandle;
  private static double busyCounter = 0;
  private static double silentFetchBusyCounter = 0;
  private static double silentPostBusyCounter = 0;
  private static double maskCounter = 0;
  private static final String CONTEXT_STATE_CHANGED = "ContextStateChanged";
  private static String currentPageId;
  public static final DataEventBus<Object> dataBus = new DataEventBus<Object>();
  public static final String DEFAULT_DATE_FORMAT = "MM/DD/YYYY hh:mm a";
  private static final String DEFAULT_NUMBER_FORMAT = "####.##";
  private static final String EMPTY_SPACE = "";
  private static EventBus eventBus = new EventBus();
  protected static boolean eventsDisabled = false;
  private static final BaseProps globalProps = new BaseProps();
  private static HashMap<String, IOContext> ioCache = new HashMap<>();
  // static final String JSON_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
  // private static final DateTimeFormat jsonDateTimeFormat =
  // DateTimeFormat.getFormat(JSON_DATE_FORMAT);
  //
  // static final String STRING_DATE_2 = "yyyy-MM-dd'T'HH:mm:ss.SSS";
  // private static final DateTimeFormat stringDate2Format =
  // DateTimeFormat.getFormat(STRING_DATE_2);
  private static Platform me;
  protected static final MetaUtil metaUtil = MetaUtil.get();
  protected static final String PAGE_STATE_CHANGED = "PageStateChanged";
  protected static HashMap<String, StringMap<Object>> pageRecords = new HashMap<String, StringMap<Object>>();
  private static HandlerRegistration resizeHandlerRegistration;
  protected static MetadataStore store;
  protected static final String UI_STATE_CHANGED = "UIStateChanged";
  private static String url = null;
  private static HashMap<String, String> roleCodeWithName = new HashMap<String, String>();
  private static boolean windowResizeChangeRendering = false;
  final static List<PushNotificationHandler> EMPTY_HANDLERS = Immutable.List();
  private static HashMap<Double, StringMap<Object>> userInfoCache = null;

  @JsIgnore
  AbstractJSONStore pushUnSubsStore;
  @JsIgnore
  AbstractJSONStore pushSubsStore;

  @JsIgnore
  private List<PushNotificationHandler> pushHandlers = EMPTY_HANDLERS;

  public boolean isClientLogsEnabled() {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      String json = storage.getItem(PREFERENCE_CACHE);
      if (json != null) {
        Object preference = JSON.parse(json);
        return JsHelper.getObjectProperty(preference, DEBUG_CACHE);
      }
    }
    return false;
  }

  public void enableClientLogs(boolean enable) {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      String json = storage.getItem(PREFERENCE_CACHE);
      Object preference = json != null ? JSON.parse(json) : JsHelper.createObject();
      JsHelper.setObjectProperty(preference, DEBUG_CACHE, enable);
      storage.setItem(PREFERENCE_CACHE, JSON.stringify(preference, null, 0));
    }
  }

  public boolean isWindowResizeChangeRendering() {
    return windowResizeChangeRendering;
  }

  public void addRole(String roleCode, String roleName) {
    roleCodeWithName.put(roleCode, roleName);
  }

  public boolean hasRole(String roleCode) {
    return roleCodeWithName.containsKey(roleCode);
  }

  public String getRoleName(String roleCode) {
    return roleCodeWithName.get(roleCode);
  }

  public String getCurrentRoleName() {
    return getRoleName(getSession().getRoleCode());
  }

  public static double busyCounter() {
    return busyCounter;
  }
  
  public static double silentFetchBusyCounter() {
    return silentFetchBusyCounter;
  }

  public static double silentPostBusyCounter() {
    return silentPostBusyCounter;
  }
  
  public static void decreaseBusyCounter() {
    if (busyCounter > 0) {
      busyCounter--;
    }
  }
  
  public static void decreaseSilentFetchBusyCounter() {
    if (silentFetchBusyCounter > 0) {
      silentFetchBusyCounter--;
    }
  }
  
  public static void decreaseSilentPostBusyCounter() {
    if (silentPostBusyCounter > 0) {
      silentPostBusyCounter--;
    }
  }

  public static double maskCounter() {
    return maskCounter;
  }

  public static void decreaseMaskCounter() {
    if (maskCounter > 0) {
      maskCounter--;
    }
  }

  public static Platform get() {
    if (me == null) {
      if (IOReactAPI.getIO().isInIframe() && IOReactAPI.getIO().getParent() != null) {
        me = IOReactAPI.getIO().getParent().getPlatform();
      } else {
        me = new Platform();
      }
    }
    return me;
  }

  public static void increaseBusyCounter() {
    busyCounter++;
  }
  
  public static void increaseSilentFetchBusyCounter() {
    silentFetchBusyCounter++;
  }
  
  public static void increaseSilentPostBusyCounter() {
    silentPostBusyCounter++;
  }

  public static void increaseMaskCounter() {
    maskCounter++;
  }

  boolean started;

  protected Platform() {
  }

  public void addListener(String event, EventHandler listener) {
    eventBus.addListener(event, listener);
  }

  public boolean hasListener(String event) {
    java.util.List<EventHandler<Object>> listeners = eventBus.handlers.get(event);
    return listeners != null ? listeners.size() > 0 : false;
  }

  public void addListeners(EventHandler listener, String... events) {
    eventBus.addListeners(listener, events);
  }

  public void addToAutoBreadcrumb(StringMap<String> breadcrumb) {
    if (breadcrumb == null)
      return;
    if (breadcrumb.get("title") == null || breadcrumb.get("target") == null) {
      this.showError("Developer Error", "Breadcrumb must have both title & target!");
      return;
    }
    List<StringMap<String>> list = (List<StringMap<String>>) dataBus.get("$autoBreadcrumb");
    if (list == null) {
      list = Immutable.List();
    } else {
      for (double i = 0; i < list.size; i++) {
        StringMap<String> bc = list.get(i);
        if (bc.get("title").equals(breadcrumb.get("title")) && bc.get("target").equals(breadcrumb.get("target"))) {
          setCurrentAutoBreadcrumbItem(bc,false);
          return;
        }
      }
    }

    StringMap<String> newbreadcrumb = JsStringMap.create();
    newbreadcrumb.merge(breadcrumb);
    newbreadcrumb.put("uuid", IOReactAPI.getIO().uuid());
    list = list.push(newbreadcrumb);
    dataBus.put("$autoBreadcrumb", list);
  }

  public void backToPreviousPage() {
    History.back();
  }

  public Boolean canRedo() {
    return (Boolean) dataBus.get("canRedo");
  }

  public Boolean canUndo() {
    return (Boolean) dataBus.get("canUndo");
  }

  public void clearAutoBreadcrumb() {
    dataBus.remove("$autoBreadcrumb");
    dataBus.remove("$currentActiveBreadcrumb");
  }

  public <V> Promise<V> confirm(String message) {
    return PopupUtility.simpleConfirmPopup(message);
  }

  public void confirmPopup(JsPlainObj configs) {
    fire("confirmPopup", configs);
  }

  public final IOContext createContext(String pageId, String name, IOPage page) {
    IOContext ioContext = ioCache.get(name);
    if (ioContext == null) {
      IOContext parent = null;
      if (name.lastIndexOf('.') != name.indexOf('.')) {
        parent = ioCache.get(name.substring(0, name.lastIndexOf('.')));
      }
      ioContext = IOContext.create(pageId, name, page, globalProps.clone(), parent);
      ioCache.put(name, ioContext);
    }
    return ioContext;
  }

  public void removeContext(String name) {
    ioCache.remove(name);
  }

  public AbstractJSONStore createJSONStore(String dataSource, String dataSourceAlias) {
    return AbstractJSONStore.create(dataSource, dataSourceAlias);
  }

  public ReadonlyRecord createReadonlyRecord(StringMap<Object> map, AbstractDataStore store) {
    return ReadonlyRecord.create(map, store);
  }

  @JsProperty(name = "current")
  public PlatformContext current() {
    if (currentPageId == null) return null;
    String state = getPageState();
    if (state == null) return null;
    IOContext context = ioCache.get(state);
    if (context == null) {
      this.showError("Missing Context", "Missing Context for the page state " + state);
      return null;
    }
    return context.platform;
  }

  public String decode(String s) {
    return GWTBase64Utils.decode(s);
  }

  public final void disableEvents(boolean eventsDisabled) {
    this.eventsDisabled = eventsDisabled;
  }

  public Record emptyRecord() {
    return AbstractDataStore.DEV_RECORD;
  }

  public String encode(String s) {
    return GWTBase64Utils.encode(s);
  }

  public void handleMultiSheetExport(String fileName, List<JsPlainObj> configs, String hideReportInfoHeaders) {
    JsPlainObj obj = JsPlainObj.$jsPlainObj("sid", getSession().getSessionId(), "fileName", fileName, "fileType",
            "Excel", "configs", configs.toJSON(), "hideReportInfoHeaders", hideReportInfoHeaders);
    fire("downloadFile", obj);
  }

  public void export(String ds, Array<Object> columns, RestAPIRequest request, String fileName, String fileType,
          String header, String custExcelTemplateCode, String itemType, Object paramJson, String skipTimezoneHeader,
          String hideReportInfoHeaders, String pageCode, String itemId, String pageId) {
    JsPlainObj obj = JsPlainObj.$jsPlainObj("sid", getSession().getSessionId(), "ds", ds, "columns", columns, "request",
            request, "fileName", fileName, "fileType", fileType, "printAllColumns", columns == null ? "Y" : "N", "h",
            header, "custExcelTemplateCode", custExcelTemplateCode, "itemType", itemType, "paramJson",
            paramJson, "skipTimezoneHeader", skipTimezoneHeader, "hideReportInfoHeaders", hideReportInfoHeaders,
            "pageCode", pageCode, "itemId", itemId, "pageId", pageId);
    fire("downloadFile", obj);
  }

  public void fire(String event, Object source) {
    eventBus.fire(event, source);
  }

  public void fireContextStoreChangedEvent() {
    if (!eventsDisabled) {
      // Console.log("State Changed...");
      fire(CONTEXT_STATE_CHANGED, globalProps);
    }
  }

  public void fireUIStoreChangedEvent() {
    if (!eventsDisabled) {
      // Console.log("State Changed...");
      fire(UI_STATE_CHANGED, globalProps);
    }
  }

  public String format(Object value, String format) {
    if (value == null)
      return EMPTY_SPACE;
    if (format == null)
      return value.toString();
    if (format.indexOf('#') != -1 && value instanceof Number) {
      return this.formatNumber((Number) value, format);
    } else {
      return this.formatDate((String) value, format);
    }
  }

  public String formatDate(String date, String format) {
    if (date == null)
      return EMPTY_SPACE;
    if (format == null) {
      format = DEFAULT_DATE_FORMAT;
    }
    return IOReactAPI.getIO().formatDate(date, format);
  }

  public String formatNumber(Object value, String format) {
    if (value == null)
      return EMPTY_SPACE;
    Number d = null;
    if (value instanceof Number) {
      d = (Number) value;
    } else if (value instanceof String) {
      try {
        d = new Double((String) value);
      } catch (Exception e) {
        return (String) value;
      }
    } else {
      return "Invalid value passed to formatNumber " + value.toString();
    }

    try {
      NumberFormat nf = null;
      if (format != null) {
        nf = NumberFormat.getFormat(format);
      } else {
        nf = NumberFormat.getFormat(DEFAULT_NUMBER_FORMAT);
      }
      return nf.format(d);
    } catch (Exception ex) {
      showError("Number Format Issue", ex.getMessage());
    }
    return d.toString();
  }

  public String getAPIUrl(String api, Object... params) {
    String _url = this.getUrl();
    if (api == null || _url == null) {
      return _url;
    }

    // Extract Location params and push them to params array
    int qidx = _url.indexOf("?");
    if (qidx > 0) {
      String urlParams = _url.substring(qidx + 1);
      if (urlParams != null && urlParams.trim().length() > 0) {
        if (urlParams.endsWith("/")) {
          urlParams = urlParams.substring(0, urlParams.lastIndexOf("/"));
        }
        for (String s : urlParams.split("&")) {
          String[] values = s.split("=");
          if (values.length == 2) {
            params[params.length] = values[0];
            params[params.length] = values[1];
          }
        }

        // Remove location params from _url
        _url = _url.substring(0, qidx);
        if (!_url.endsWith("/")) {
          _url += "/";
        }
      }
    }

    // Add apiname to actual url (after removing query string)
    _url += api;

    // If params exist, add them at the end of the url
    if (params != null && params.length > 0 && params.length % 2 == 0) {

      StringBuilder paramsSb = new StringBuilder();
      boolean isName = true;
      String name = null;
      for (Object obj : params) {
        if (isName) {
          if (obj instanceof String) {
            name = (String) obj;
            if (paramsSb.length() > 0) {
              paramsSb.append("&");
            }
            paramsSb.append(name).append("=");
          } else {
            showError("Incorrect call to getAPIUrl",
                    "getAPIUrl(String api, Object... params, Object...) should be String, Object, String, Object etc.");
            break;
          }
        } else {
          paramsSb.append(obj);
        }
        isName = !isName;
      }
      if (paramsSb.length() > 0) {
        if (_url.indexOf("?") > 0) {
          _url += "&";
        } else {
          _url += "?";
        }
        _url += paramsSb.toString();
      }
    }
    return _url;
  }

  public final Object getContextValue(String context, String profileCode) {
    Array<String> path = JsArray.<String>create();
    path.push("root");
    path.push(context);
    path.push(profileCode);
    Object val = store.getWithPath(path);
    // Console.log("Profile: " + profileCode + "=" + val);
    return val;
  }

  public String getCurrentPageId() {
    return currentPageId;
  }

  @JsProperty(name = "userId")
  public Double getCurrentUserId() {
    return getSession().getValue("userId");
  }

  @JsProperty(name = "dataBus")
  public DataEventBus<Object> getDataEventBus() {
    return dataBus;
  }

  public AbstractDataStore getDataStoreByPageState(String dataSource, String pageState) {
    return AbstractDataStore.getDataStoreFromCache(dataSource, null, pageState);
  }

  @JsProperty(name = "$props")
  public BaseProps getGlobalProps() {
    return globalProps;
  }

  public final Object getGlobalValue(String profileCode) {
    return getContextValue("global", profileCode);
  }

  public AbstractJSONStore getJSONStore(String dataSourceAlias) {
    return AbstractJSONStore.get(dataSourceAlias);
  }

  public LocaleManager getLocaleManager() {
    return LocaleManager.get();
  }

  public Double getNumberProperty(Map<Object> md, String key) {
    return (Double) md.get(key);
  }

  public final Object getOrgAttribute(String attribute) {
    JsPlainObj orgAttributes = (JsPlainObj) getContextValue("profile", "OA");
    if (orgAttributes != null) {
      return orgAttributes.getObj(attribute);
    }
    return null;
  }

  public String getPageState() {
    String state = getStateNameByPageId(currentPageId);
    if (state == null) {
      this.showError("Invalid Page ID", currentPageId + " is not a valid Page ID");
    }
    return state;
  }

  public String getPrettyDate(String date, String format) {
    if (date == null)
      return EMPTY_SPACE;
    try {
      return IOReactAPI.getIO().formatPrettyDate(date, format);
    } catch (Exception e) {
      Console.error("Invalid date value " + date + " passed to formatDate!");
      return date;
    }
  }

  public final Object getDictValue(String key) {
    Dictionary info = null;
    try {
      info = Dictionary.getDictionary("dictInfo__");
    } catch (Exception e) {
      // ignore me
    }
    if (info != null) {
      return info.get(key);
    }
    return null;
  }

  public final Object getProfileValue(String profileCode) {
    return getContextValue("profile", profileCode);
  }

  public final String getObjectUid(String objectName) {
    if (objectName == null) {
      return null;
    }
    // access map contains object names in lower case
    objectName = objectName.toLowerCase();
    JsPlainObj accessObj = (JsPlainObj) getContextValue("access", objectName);
    if (accessObj != null) {
      return accessObj.getStr("id");
    }
    return null;
  }

  public Object getProperty(Map<Object> md, String key) {
    return md.get(key);
  }

  public String getSelectItemInDesigner() {
    return (String) this.dataBus.get("$selectedItemInDesigner");
  }

  public Session getSession() {
    return Session.get();
  }

  public JsObject getSessionData() {
    return getSession().getSessionData();
  }

  /*
   * public Record getPageRecord() { return globalProps.mdHelper != null ?
   * pageRecords.get(globalProps.mdHelper.getPageId()) : null; }
   */

  public final Object getSessionValue(String profileCode) {
    return getContextValue("session", profileCode);
  }

  public String getStateNameByPageId(String pageId) {
    StringMap<Object> r = pageRecords.get(pageId);
    if (r != null) {
      return (String) r.get("pageState");
    }
    return null;
  }

  public String getStringProperty(Map<Object> md, String key) {
    return (String) this.getProperty(md, key);
  }

  public TwilUtils getTwilInstance(Object props, Double orgId, String url, String receiver, String twilNumber,
          String datasourceAlias) {
    return TwilUtils.getInstance(props, orgId, url, receiver, twilNumber, datasourceAlias);
  }

  public StoreHelper getUiHelper() {
    return globalProps.uiHelper;
  }

  public final Map<Object> getUIMetadataById(String itemId) {
    return globalProps.uiHelper.item(itemId);
  }

  public final Object getUIMetadataIn(Array path) {
    return globalProps.uiHelper.getStore().getWithPath(path);
  }

  @JsProperty(name = "url")
  public String getUrl() {
    if (url == null) {
      url = Window.Location.getParameter("url");
      if (url == null) {

        String path = Window.Location.getPath();
        if (path == null)
          path = "/";
        String protocol = Window.Location.getProtocol();
        if (protocol == null) {
          protocol = HTTP_COLON;
        }
        String hostname = Window.Location.getHostName();
        if (hostname == null) {
          hostname = "localhost";
        }
        String port = Window.Location.getPort();
        if (port == null || port.trim().length() == 0 || "80".equals(port) || "443".equals(port)) {
          port = null;
        }
        String context = "/";
        int idx = path.lastIndexOf("/");
        if (idx > 0) {
          context = path.substring(0, idx + 1);
        }
        url = protocol + "//" + hostname + (port != null ? (":" + port) : "") + context;
      }
      if (url.charAt(url.length() - 1) != '/') {
        url += '/';
      }

      if (Window.Location.getParameter("url") == null) {
        String qs = Window.Location.getQueryString();
        if (qs != null && qs.trim().length() > 0) {
          url += qs;
        }
      }
    }
    return url;
  }

  public void handleError(Object error) {
    if (error instanceof String) {
      this.showError(null, error);
    } else if (error instanceof Error) {
      Error e = (Error) error;
      if (!"AbortError".equals(e.name)) {
        this.showError(e.name, e.message);
      }
    } else if (error instanceof IOException) {
      IOException e = (IOException) error;
      this.showError(e.getTitle(), e.getMessage());
    } else if (error instanceof Throwable) {
      this.showError("Unexpected Error", ((Throwable) error).getMessage());
    }
  }

  public void handleException(Throwable t) {
    IOReactAPI.getIO().reactPlatform().handleException(t.getMessage());
    try {
      throw t;
    } catch (IOException e) {
      this.showError(e.getTitle(), e.getMessage());
    } catch (ExpressionException e) {
      this.showError("Expression Error", e.getMessage());
    } catch (Throwable e) {
      GWT.log("Error", e);
      this.showError("Unexpected Error", e.getMessage());
    }
  }

  public void hideMask() {
    showBusy(false, null);
  }

  @JsProperty(name = "ioType")
  public String ioType() {
    return "Platform";
  }

  public IOContext iox(String stateName) {
    return ioCache.get(stateName);
  }

  public boolean isDebugEnabled() {
    return "Y".equals(getProfileValue("ENABLE_DEBUG"));
  }

  // public final void updateAppData(Map<Object> md, boolean undoable, String
  // prop, Object value) {
  // try {
  // globalProps.mdHelper.use(globalProps.mdHelper.getStore().updateAppData(itemId(md),
  // prop, value));
  // globalProps.md = globalProps.mdHelper.rootMetaData();
  // fireStoreChangedEvent(undoable);
  // } catch (Throwable t) {
  // handleException(t);
  // }
  // }

  public boolean isDeveloperMode() {
    return getSession().isDeveloper() && "Y".equals(getProfileValue("DEVELOPER_MODE"));
  }

  public boolean isSiteDeveloper() {
    return hasRole("SITE_DEVELOPER");
  }

  public final boolean isExpression(String text) {
    return ExpressionEngine.isExpression(text);
  }

  public boolean isHttps() {
    return getUrl().toLowerCase().startsWith("https");
  }

  public boolean isOrgPage() {
    return false;
  }

  public boolean isPublished() {
    return false;
  }

  public boolean isReportPage() {
    return false;
  }

  public boolean isReportDeveloper() {
    return false;
  }

  @JsIgnore
  public void loadProfiles(JsPlainObj profiles) {
    List path = Immutable.List().push("root").push("profile");
    store = (MetadataStore) store.mergeIn(path, profiles);
  }

  @JsIgnore
  public void loadAccesses(JsPlainObj accesses) {
    List path = Immutable.List().push("root").push("access");
    store = (MetadataStore) store.mergeIn(path, accesses);
  }

  public final Map<Object> mergeUIMetadata(Map<Object> md, JsPlainObj value) {
    return mergeUIMetadataById(itemId(md), value);
  }

  public final Map<Object> mergeUIMetadataById(String itemId, JsPlainObj value) {
    if (globalProps.uiHelper == null) {
      return null;
    }
    // Console.clear();
    // Console.log("xxx mergeMetadataById " + itemId);
    // Console.log(value);
    MetadataStore oldStore = globalProps.uiHelper.getStore();
    MetadataStore newStore = MetadataStore.mergeMetadata(globalProps.uiHelper.getStore(), itemId, value);
    if (oldStore == newStore) {
      // Console.log("xxx no changes...");
    } else {
      globalProps.uiHelper.use(newStore);
      globalProps.uimd = globalProps.uiHelper.rootMetaData();
      fireUIStoreChangedEvent();
    }
    return globalProps.uiHelper.item(itemId);
  }

  public void notify(JsPlainObj obj) {
    fire("notify", obj);
  }

  public PlatformContext of(String stateName) {
    IOContext iox = ioCache.get(stateName);
    if (iox != null) {
      return iox.platform;
    } else {
      this.showError("Developer Error", "Missing platform for state " + stateName);
    }
    return null;
  }

  public JsHandlerRegisteration onMouseDownOutside(final Element e, JsEventCallback callback) {
    HandlerRegistration handlerRegistration = Event.addNativePreviewHandler(new NativePreviewHandler() {
      @Override
      public void onPreviewNativeEvent(NativePreviewEvent event) {
        Element target = Element.as(event.getNativeEvent().getEventTarget());
        if ((event.getTypeInt() == Event.ONMOUSEDOWN || event.getTypeInt() == Event.ONTOUCHSTART)
                && !e.isOrHasChild(target)) {
          callback.execute(event.getNativeEvent());
        }
      }
    });
    return new JsHandlerRegisteration(handlerRegistration);
  }

  public JsHandlerRegisteration onMouseDownOutsideArray(final Array<Element> array, JsEventCallback callback,
          String className) {
    HandlerRegistration handlerRegistration = Event.addNativePreviewHandler(new NativePreviewHandler() {
      @Override
      public void onPreviewNativeEvent(NativePreviewEvent event) {
        if (event.getTypeInt() == Event.ONKEYDOWN && event.getNativeEvent().getKeyCode() == KeyCodes.KEY_ESCAPE) {
          event.cancel();
          callback.execute(event.getNativeEvent());
          return;
        }
        if (!(event.getTypeInt() == Event.ONMOUSEDOWN || event.getTypeInt() == Event.ONTOUCHSTART)) {
          return;
        }
        Element target = Element.as(event.getNativeEvent().getEventTarget());
        boolean insideClick = false;
        for (int i = 0; i < array.getLength(); i++) {
          Element element = array.get(i);
          if (element.isOrHasChild(target)) {
            insideClick = true;
          }
        }

        if (!insideClick && className != null) {
          Element parent = target;
          while (parent != null) {
            // parent.getClassName() is returning SVGStringList when clicked on
            // fusioncharts and hence hasClassName is throwing as indexOf() not
            // found
            if ("string".equals(JsUtils.typeOf(parent.getClassName())) && parent.hasClassName(className)) {
              insideClick = true;
              break;
            }
            parent = parent.getParentElement();
          }
        }
        if (!insideClick) {
          callback.execute(event.getNativeEvent());
        }
      }
    });
    return new JsHandlerRegisteration(handlerRegistration);
  }

  public void publish(String key, Object value) {
    dataBus.put(key, value);
  }

  public void register(String itemType, StatelessComponent<BaseProps> comp) {
    metaUtil.register(itemType, comp);
  }

  public void registerComponentManager(String itemType, ComponentManager compMgr) {
    metaUtil.registerComponentManager(itemType, compMgr);
    register(itemType, compMgr.getComponent(this));
    register(itemType + ".dev", compMgr.getDevComponent(this));
  }

  public void registerExitHandler(Object fn) {
    IOReactAPI.getIO().registerExitHandler(fn);
  }

  public Promise<Array<Object>> registerStates(Array<String> pageUids) {
    return IOReactAPI.getIO().registerStates(pageUids);
  }

  public final void removeContextValue(String context, String code) {
    Array<String> path = JsArray.<String>create();
    path.push("root");
    path.push(context);
    path.push(code);
    // Console.log("Setting " + context + " context: " + code + "=" + value);
    store = store.deleteWithPath(path);
    fireContextStoreChangedEvent();
  }

  public final void removeGlobalValue(String key) {
    removeContextValue("global", key);
  }

  public void removeListener(String event, EventHandler eventHandler) {
    eventBus.removeListener(event, eventHandler);
  }

  public void removeListeners(EventHandler eventHandler, String... events) {
    eventBus.removeListeners(eventHandler, events);
  }

  public JsAnimationHandle requestAnimationFrame(final JsAnimationCallback callback, final Element ele) {
    AnimationHandle ah = AnimationScheduler.get().requestAnimationFrame(new AnimationCallback() {
      @Override
      public void execute(double timestamp) {
        callback.execute(timestamp);
      }
    }, ele != null ? ele : Document.get().getBody());
    return new JsAnimationHandle(ah);
  }

  public void setCacheValue(String variable, Object value) {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      Object object = JsHelper.createObject();
      String cacheName = "io-cache-" + Session.get().getSessionKey();
      if (storage.getItem(cacheName) != null) {
        String _cachedValues = storage.getItem(cacheName);
        if (_cachedValues != null && _cachedValues.trim().length() > 0) {
          object = JSON.parse(_cachedValues);
        }
      }
      if (value == null) {
        JsHelper.removeProperty(object, variable);
      } else {
        JsHelper.setObjectProperty(object, variable, value);
      }
      storage.setItem(cacheName, JSON.stringify(object, null, 0));
    }
  }

  public Object getCacheValue(String variable) {
    final Storage storage = Storage.getLocalStorageIfSupported();
    if (storage != null) {
      String cacheName = "io-cache-" + Session.get().getSessionKey();
      String _cachedValues = storage.getItem(cacheName);
      if (_cachedValues != null && _cachedValues.trim().length() > 0) {
        Object object = JSON.parse(_cachedValues);
        return JsHelper.getObjectProperty(object, variable);
      }
    }
    return null;
  }

  public final void setContextValue(String context, String code, Object value) {
    Array<String> path = JsArray.<String>create();
    path.push("root");
    path.push(context);
    path.push(code);
    // Console.log("Setting " + context + " context: " + code + "=" + value);
    store = store.setWithPath(path, value);
    fireContextStoreChangedEvent();
  }

  public void setCurrentAutoBreadcrumbItem(StringMap<String> breadcrumb,boolean showAllBreadCrumbs) {
    List<StringMap<String>> list = (List<StringMap<String>>) dataBus.get("$autoBreadcrumb");
    if (list != null) {
      double index = list.indexOf(breadcrumb);
      if (index != -1) {
        if(!showAllBreadCrumbs) {
        	list = list.take(index + 1);
        }
        dataBus.put("$autoBreadcrumb", list);
      }
    }
  }
  
  public void setCurrentActiveBreadcrumbItem(StringMap<String> breadcrumb) {
	    if (breadcrumb != null) {
	        dataBus.put("$currentActiveBreadcrumb", breadcrumb);
	    }
	}

  public void removeActiveBreadCrumbItem() {
	    dataBus.remove("$currentActiveBreadcrumb");
	}
  
  public void setCurrentPageId(String currentPageId) {
    this.currentPageId = currentPageId;
  }

  public final void setGlobalValue(String profileCode, Object value) {
    setContextValue("global", profileCode, value);
  }

  public final void setProfileValue(String profileCode, Object value) {
    setContextValue("profile", profileCode, value);
  }

  public final void setSessionValue(String profileCode, Object value) {
    setContextValue("session", profileCode, value);
  }

  public final BaseProps setupUIPage(JsPlainObj json) {
    if (globalProps.uiHelper == null) {
      globalProps.uiHelper = new StoreHelper("ui", MetadataStore.fromJson(json, null, null));
      globalProps.uimd = globalProps.uiHelper.rootMetaData();
    }
    return globalProps;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public void showBusy(boolean busy, String message) {
    if (busy) {
      busyCounter++;
    } else {
      busyCounter--;
    }
    if (busyCounter < 0) {
      busyCounter = 0;
    }
    // Console.log("busyCounter: " + busyCounter, busy, message);
    fire("Busy", JsPlainObj.$jsPlainObj("count", busyCounter, "message", message));
  }

  @JsIgnore
  public void showError(String title, Object message) {
    showError(title, message, false);
  }

  public void showError(String title, Object message, boolean dangerouslySetInnerHTML) {
    // Console.error(title, message);
    if (message != null && !(React.isValidElement(message) || message instanceof String
            || message instanceof elemental2.core.Error || message instanceof Throwable)) {
      showError("Invalid Argument Passed In ShowError",
              "Message type must be either react element, string or error/exception.");
      return;
    }

    if (message instanceof elemental2.core.Error) {
      message = ((elemental2.core.Error) message).message;
    } else if (message instanceof Throwable) {
      message = ((Throwable) message).getMessage();
    }

    JsPlainObj obj = JsPlainObj.$jsPlainObj("title", title, "message", message, "level", "error", "autoDismiss", 0,
            "dangerouslySetInnerHTML", dangerouslySetInnerHTML);
    notify(obj);
  }

  public void showInfo(String title, Object message, Double autoDismissInterval) {
    showMessage(title, message, "info", autoDismissInterval != null ? autoDismissInterval.intValue() : 5);
  }

  public void showMask(String message) {
    showBusy(true, message);
  }

  private void showMessage(String title, Object message, String level, int autoDismiss) {
    if (message != null && !(React.isValidElement(message) || message instanceof String)) {
      showError("Invalid Argument Passed In show " + level, "Message type must be either react element or string");
      return;
    }
    JsPlainObj obj = JsPlainObj.$jsPlainObj("title", title, "message", message, "level", level, "autoDismiss",
            autoDismiss);
    notify(obj);
  }

  public void showSuccess(String title, Object message, Double autoDismissInterval) {
    showMessage(title, message, "success", autoDismissInterval != null ? autoDismissInterval.intValue() : 5);
  }

  public void showValidationFailures(Array<StringMap<Object>> validationErrors) {
    if (validationErrors == null) {
      return;
    }
    List<StringMap<Object>> imlist = Immutable.List(validationErrors);
    fire("showValidationFailures", imlist);
  }

  public void showWarning(String title, Object message) {
    showMessage(title, message, "warning", 0);
  }

  public void start() {
    if (started) {
      return;
    }
    started = true;
    try {
      HotKeys.init();
      // Console.clear();
    } catch (Exception e) {
      // ignore me
    }
    globalProps.platform = this;
    JsPlainObj global = new JsPlainObj();
    JsPlainObj profile = new JsPlainObj();
    JsPlainObj session = new JsPlainObj();
    JsPlainObj ui = new JsPlainObj();
    profile.set("SHOW_HEADER", "Y");
    profile.set("DEVELOPER_MODE", "N");
    JsPlainObj data = JsPlainObj.$jsPlainObj("itemId", "store", "itemType", "Store", "profile", profile, "global",
            global, "session", session, "ui", ui);
    store = MetadataStore.fromJson(data, null, null);
    globalProps.set("io-width", Window.getClientWidth());
    globalProps.set("io-height", Window.getClientHeight());
    globalProps.set("io-w", Window.getClientWidth());
    globalProps.set("io-h", Window.getClientHeight());
    if (resizeHandlerRegistration != null) {
      resizeHandlerRegistration.removeHandler();
    }
    // TODO: Cleanup on app close
    resizeHandlerRegistration = Window.addResizeHandler(new ResizeHandler() {
      @Override
      public void onResize(final ResizeEvent event) {
        globalProps.set("io-width", event.getWidth());
        globalProps.set("io-height", event.getHeight());
        globalProps.set("io-h", Window.getClientHeight());
        globalProps.set("io-w", Window.getClientWidth());
        if (animationHandle != null) {
          animationHandle.cancel();
        }
        animationHandle = AnimationScheduler.get().requestAnimationFrame(new AnimationCallback() {
          @Override
          public void execute(double timestamp) {
            dataBus.put("io-height", event.getHeight());
            dataBus.put("io-width", event.getWidth());
            windowResizeChangeRendering = true;
            fireUIStoreChangedEvent();
            windowResizeChangeRendering = false;
            // if (currentPageId != null)
            // ioCache.get(currentPageId).platform.fireStoreChangedEvent(false);
          }
        }, Document.get().getBody());
      }
    });
    IOReactAPI.startReact(getGlobalProps());
    // IOReactAPI.startReact(globalProps);
  }

  public String toTitleCase(String str) {
    return StringUtil.toTitleCase(str);
  }

  public final void updateUIMetadata(Map<Object> md, String prop, Object value) {
    updateUIMetadataById(itemId(md), prop, value);
  }

  public void updateUIMetadataById(String itemId, String prop, Object value) {
    try {
      if (globalProps.uiHelper == null)
        return;
      // Console.clear();
      Map<Object> oldUimd = globalProps.uimd;
      globalProps.uiHelper.use(MetadataStore.updateMetadata(globalProps.uiHelper.getStore(), itemId, prop, value));
      globalProps.uimd = globalProps.uiHelper.rootMetaData();
      if (oldUimd != globalProps.uimd) {
        fireUIStoreChangedEvent();
      }
    } catch (Throwable t) {
      handleException(t);
    }
  }

  public void updateUIMetadataIn(Array path, Object value) {
    try {
      globalProps.uiHelper.use(globalProps.uiHelper.getStore().updateMetadataWithPath(path, value));
      globalProps.uimd = globalProps.uiHelper.rootMetaData();
      fireUIStoreChangedEvent();
    } catch (Throwable t) {
      handleException(t);
    }
  }

  public String getHideHeaderParam() {
    HashMap<String, String> urlParams = getUrlParams();
    if (urlParams == null || urlParams.isEmpty()) {
      return "N";
    }
    return urlParams.get(HIDE_HEADER);
  }

  private HashMap<String, String> getUrlParams() {
    String url = getUrl();
    if (url == null || url.trim().length() == 0 || url.indexOf("?") == -1) {
      return null;
    }
    String urlParams = url.substring(url.indexOf("?") + 1);
    if (urlParams != null && urlParams.trim().length() > 0) {
      HashMap<String, String> paramsMap = new HashMap<>();
      if (urlParams.endsWith("/")) {
        urlParams = urlParams.substring(0, urlParams.lastIndexOf("/"));
      }
      for (String s : urlParams.split("&")) {
        String[] values = s.split("=");
        if (values.length == 2) {
          paramsMap.put(values[0], values[1]);
        }
      }
      return paramsMap;
    }
    return null;
  }

  public String getUrlParam(String param) {
    HashMap<String, String> params = getUrlParams();
    if (params != null) {
      return params.get(param);
    }
    return null;
  }

  public Function[] getAllFunctions() {
    return ExpressionEngine.getAllFunctions();
  }

  public String[] getAllOperators() {
    return ExpressionEngine.getAllOperators();
  }

  public boolean isBrowserUrl(String url) {
    if (url == null) {
      return false;
    }
    return url.startsWith(HTTP_COLON) || url.startsWith(HTTPS_COLON) ||
            url.startsWith(MAILTO_COLON) || url.startsWith(TEL_COLON);
  }

  public Object getUserTimeZone() {
    return getProfileValue(USER_TIMEZONE);
  }

  public Object getUserDateFormat() {
    return getProfileValue(USER_DATE_FORMAT);
  }

  public Object getUserTimeFormat() {
    return getProfileValue(USER_TIME_FORMAT);
  }

  public Object getDefaultDateFormat() {
    return getOrgAttribute(DEFAULT_DATE_FORMAT_KEY);
  }

  public String stringToDate(String date, String format, boolean isStringDate2) {
    if (date == null)
      return EMPTY_SPACE;
    return IOReactAPI.getIO().stringToDate(date, format, isStringDate2);
  }

  public String getSubDomainParamValue() {
    return getUrlParam("a");
  }

  public void toggleTransactionMask(boolean mask) {
    boolean maskTransaction;
    String maskPage;
    if (mask) {
      increaseBusyCounter();
      increaseMaskCounter();
      maskTransaction = true;
      maskPage = "Y";
    } else {
      decreaseBusyCounter();
      decreaseMaskCounter();
      maskTransaction = false;
      maskPage = "N";
    }
    Platform.get().fire("TransactionSave", JsPlainObj.$jsPlainObj("count", Platform.busyCounter(), "message",
            "Posting Changes...", "maskPage", Platform.maskCounter(), "silent", false, "maskTransaction",
            maskTransaction));
  }

  public Array<StringMap<Object>> getUnsubscribePushNotificationRows() {
    Array<StringMap<Object>> rows = getUnsubscribePushNotificationRows(pushHandlers);
    pushHandlers = EMPTY_HANDLERS;
    return rows;
  }

  private Array<StringMap<Object>> getUnsubscribePushNotificationRows(List<PushNotificationHandler> matchingHandlers) {
    if (matchingHandlers.size == 0 || pushHandlers.size == 0) {
      return null;
    }
    Array<StringMap<Object>> rows = JsArray.create();
    pushHandlers = pushHandlers.withMutations(new WithMutationsCallback<List<PushNotificationHandler>>() {
      @Override
      public void doMutaion(io.cloudio.client.immutablejs.List<PushNotificationHandler> collection) {
        matchingHandlers.forEach((h, index) -> {
          collection.delete(collection.indexOf(h));
          StringMap<Object> row = JsStringMap.create();
          row.put("subscriptionUid", h.getSubscriptionUid());
          row.put("context", h.getContext());
          if (h.isNotifyOthers()) {
            row.put("notifyOthers", "Y");
          }
          Array<String> attributes = h.getAttributes();
          if (attributes != null && attributes.getLength() > 0) {
            for (int i = 0; i < attributes.getLength(); i++) {
              row.put("attribute" + (i + 1), attributes.get(i));
            }
          }
          rows.push(row);
          return true;
        });
      };
    });
    return rows;
  }

  public void notifyPushNotification(String context, Object data, Array<String> attributes) {
    if (pushHandlers.size == 0) {
      return;
    }
    List<PushNotificationHandler> matchingHandlers = pushHandlers.filter((h, i) -> h.compareWith(context, attributes));
    matchingHandlers.forEach((h, index) -> {
      if (h.getHandler() != null) {
        h.getHandler().handleEvent(context, data);
      }
      return true;
    });
  }

  public PushNotificationHandler subscribePushNotification(String context, String[] attrs, EventHandler handler,
          boolean notifyOthers) {
    Array<String> attributes = JsArray.create(attrs);
    if (pushSubsStore == null) {
      pushSubsStore = createJSONStore("IOPushNotificationSubs", "IOPushNotificationSubs");
    }
    StringMap<Object> row = JsStringMap.create();
    row.put("context", context);
    if (notifyOthers) {
      row.put("notifyOthers", "Y");
    }
    if (attributes != null && attributes.getLength() > 0) {
      for (int i = 0; i < attributes.getLength(); i++) {
        row.put("attribute" + (i + 1), attributes.get(i));
      }
    }
    PushNotificationHandler pushNotificationHandler = new PushNotificationHandler(this, context, handler, attributes,
            notifyOthers);
    pushSubsStore.saveRow(row).then(r -> {
      String subscriptionUid = (String) r.get("subscriptionUid");
      pushHandlers = pushHandlers.push(pushNotificationHandler);
      pushNotificationHandler.setSubscriptionUid(subscriptionUid);
      return Promise.resolve(row);
    });
    return pushNotificationHandler;
  }

  private Promise<Object> unsubscribePushNotification(List<PushNotificationHandler> matchingHandlers) {
    if (matchingHandlers.size == 0 || pushHandlers.size == 0) {
      return Promise.resolve(true);
    }
    Array<StringMap<Object>> rows = getUnsubscribePushNotificationRows(matchingHandlers);
    if (rows == null || rows.getLength() == 0) {
      return Promise.resolve(true);
    }
    if (pushUnSubsStore == null) {
      pushUnSubsStore = createJSONStore("IOPushNotificationUnSubs", "IOPushNotificationUnSubs");
    }
    pushHandlers = EMPTY_HANDLERS;
    if (InternetService.isOnlineMode()) {
      return pushUnSubsStore.save(rows);
    }
    return Promise.resolve(true);

  }

  public void unsubscribePushNotification(String context, String[] attr) {
    if (pushHandlers.size == 0) {
      return;
    }
    Array<String> attributes = JsArray.create(attr);
    List<PushNotificationHandler> matchingHandlers = pushHandlers.filter((h, i) -> h.compareWith(context, attributes));
    unsubscribePushNotification(matchingHandlers);

  }

  public void unsubscribePushNotificationHandler(PushNotificationHandler handler) {
    List<PushNotificationHandler> list = EMPTY_HANDLERS;
    list = list.push(handler);
    unsubscribePushNotification(list);
  }

  public Promise<Object> clearAllPushNotificationSubscription() {
    return unsubscribePushNotification(pushHandlers);
  }
  
  public StringMap<Object> getUserInfo(Double userId) {
    if (userInfoCache == null || userInfoCache.isEmpty()) {
      return null;
    }
    return userInfoCache.get(userId);
  }
  
  public void cacheUserInfo(Double userId, StringMap<Object> info) {
    if (userInfoCache == null) {
      userInfoCache = new HashMap<Double, StringMap<Object>>();
    }
    userInfoCache.put(userId, info);
  }

  public void setUserInfoCache(StringMap<Object>[] usersInfo) {
    if (usersInfo != null && usersInfo.length > 0) {
      userInfoCache = new HashMap<Double, StringMap<Object>>();
      for (int i = 0; i < usersInfo.length; i++) {
        StringMap<Object> info = usersInfo[i];
        Object userId = info.get("userId");
        if (userId instanceof Double) {
          userInfoCache.put((Double) userId, info);
        }
      }
    }
  }
}
