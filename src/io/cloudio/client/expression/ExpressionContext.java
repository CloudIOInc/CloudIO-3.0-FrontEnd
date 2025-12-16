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

package io.cloudio.client.expression;

import com.google.gwt.http.client.URL;
import com.google.gwt.user.client.Window;

import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.AbstractJSONStore;
import io.cloudio.client.data.Record;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.shared.IOException;

public class ExpressionContext implements IContext {

  public static enum Status {
    PENDING, SUCCESS, ERROR
  }

  private AbstractDataStore dataStore;
  private Record record;
  private Record recordData;
  Throwable error;
  Status currentStatus = Status.PENDING;
  Object result;
  private PlatformContext platform;
  private StringMap<Object> props;

  public Throwable getError() {
    return error;
  }

  public void setError(Throwable error) {
    this.error = error;
    currentStatus = Status.ERROR;
  }

  public boolean hasErroredOut() {
    return this.error != null;
  }

  public boolean isRunning() {
    return this.currentStatus == Status.PENDING;
  }

  public boolean isComplete() {
    return !this.isRunning();
  }

  public boolean isSuccess() {
    return this.currentStatus == Status.SUCCESS;
  }

  public Record getRecordData() {
    return recordData;
  }

  public void setRecordData(Record recordData) {
    this.recordData = recordData;
  }

  public AbstractDataStore getDataStore() {
    return dataStore;
  }

  public void setDataStore(AbstractDataStore dataStore) {
    this.dataStore = dataStore;
  }

  public Record getRecord() {
    return record;
  }

  public ExpressionContext(PlatformContext platform, Record record, StringMap<Object> props) {
    this.platform = platform;
    this.record = record;
    this.props = props;
  }

  public static Object resolveVariable(String variable, PlatformContext platform, Record record,
          StringMap<Object> props) {
    String attr = variable;
    int idx = variable.indexOf('.');
    Record r = record;
    if (idx != -1) {
      String dsAlias = variable.substring(0, idx);
      attr = variable.substring(idx + 1);
      if ("session".equals(dsAlias)) {
        if ("lang".equals(attr)) {
          return platform.getLocaleManager().getActiveLanguage();
        }
        return JsHelper.getObjectProperty(Session.get().getSessionData(), attr);
      } else if ("profile".equals(dsAlias)) {
        return platform.getProfileValue(attr);
      } else if ("this".equals(dsAlias)) {
        StringMap<Object> controller = IOReactAPI.getIO().getControllerInstance(platform.getPageState());
        if (controller != null) {
          return JsHelper.getObjectProperty(controller, attr);
        }
        return null;
      } else if ("global".equals(dsAlias)) {
        return Platform.get().getGlobalValue(attr);
      } else if ("cache".equals(dsAlias)) {
        return platform.getCacheValue(attr);
      } else if ("params".equals(dsAlias)) {
        String val = JsHelper.getObjectProperty(IOReactAPI.getIO().getStateService().getParams(), attr);
        if (val != null) {
          val = URL.decodeQueryString(val);
        }
        return val;
      } else if ("screen".equals(dsAlias)) {
        switch (attr) {
        case "isExtraSmall":
          return IOReactAPI.getIO().isExtraSmallScreen();
        case "isMedium":
          return IOReactAPI.getIO().isMediumScreen();
        case "isLarge":
          return IOReactAPI.getIO().isLargeScreen();
        case "isExtraLarge":
          return IOReactAPI.getIO().isExtraLargeScreen();
        case "isSmallUp":
          return IOReactAPI.getIO().isSmallScreenUp();
        case "isMediumUp":
          return IOReactAPI.getIO().isMediumScreenUp();
        case "isLargeUp":
          return IOReactAPI.getIO().isLargeScreenUp();
        case "height":
          return Window.getClientHeight();
        case "width":
          return Window.getClientWidth();
        }
      } else if ("props".equals(dsAlias)) {
        if (props == null) {
          platform.showError("Invalid Expression", "props cannot be used in this expression [" + variable + "]");
          return null;
        }
        if (attr != null) {
          String[] innerAttr = attr.split("\\.");
          if (innerAttr.length > 1) {
            Object value = props;
            for (String s : innerAttr) {
              if (value instanceof Record) {
                value = ((Record) value).get(s);
              } else {
                value = JsHelper.getObjectProperty(value, s);
              }
              if (value == null) {
                break;
              }
            }
            return value;
          } else {
            return JsHelper.getObjectProperty(props, attr);
          }
        } else {
          return null;
        }
      } else if ("page".equals(dsAlias)) {
        return platform.getData(attr);
      } else if ("$page".equals(dsAlias)) {
        idx = attr.indexOf('.');
        if (idx == -1) {
          throw new IOException("Developer Issue",
                  "Missing itemId property in expression [" + variable + "]");
        }
        String itemId = attr.substring(0, idx);
        attr = attr.substring(idx + 1);
        Map<Object> item = platform.item(itemId);
        if (item != null) {
          Object value = item.get(attr);
          if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
          }
          throw new IOException("Developer Error",
                  "Unsupported property [" + attr + "] passed in expression [" + variable + "]");
        } else {
          throw new IOException("Developer Error",
                  "Invalid itemId [" + itemId + "] passed in expression [" + variable + "]");
        }
      } else if ("transaction".equals(dsAlias)) {
        idx = attr.indexOf('.');
        if (idx == -1) {
          throw new IOException("Developer Issue",
                  "Missing transactionCode in  expression [" + variable + "]");
        }
        String transactionCode = attr.substring(0, idx);
        attr = attr.substring(idx + 1);
        if ("$dirty".equalsIgnoreCase(attr)) {
          return platform.isTransactionDirty(transactionCode);
        } else if ("$busy".equalsIgnoreCase(attr)) {
          return platform.isTransactionBusy(transactionCode);
        } else {
          throw new IOException("Developer Error",
                  "Invalid attr [" + attr + "] in expression [" + variable + "]");
        }
      }
      AbstractDataStore store = platform.getDataStoreByPageState(dsAlias, platform.getPageState());

      if (store == null && ("$busy".equalsIgnoreCase(attr) || "$size".equalsIgnoreCase(attr))) {
        AbstractJSONStore jsonStore = platform.getJSONStore(dsAlias);
        if (jsonStore != null) {
          if ("$busy".equalsIgnoreCase(attr)) {
            return jsonStore.busy;
          } else if ("$size".equalsIgnoreCase(attr)) {
            return jsonStore.size();
          }
        }
      }

      if (store == null) {
        throw new IOException("Developer Error", "Missing store with alias " + dsAlias);
      }
      if ("$dirty".equalsIgnoreCase(attr)) {
        return store.isDirty();
      } else if ("$hasfilters".equalsIgnoreCase(attr)) {
        return store.hasFilters();
      } else if ("$selectedCount".equalsIgnoreCase(attr)) {
        return store.getSelectedRecordsSize();
      } else if ("$size".equalsIgnoreCase(attr)) {
        return store.size();
      } else if ("$totalLength".equalsIgnoreCase(attr)) {
        return store.getTotalLength();
      } else if ("$currentRecordIndex".equalsIgnoreCase(attr)) {
        return store.getCurrentRecordIndex();
      } else if ("$busy".equalsIgnoreCase(attr)) {
        return store.busy;
      }
      if (r == null || (!store.isProxyEnabled() && r.store != store)) {
        r = store.getCurrentRecord();
      }

      /*
       * If we are evaluating the expression in nested loop(ActionloopRecords),
       * we should evaluate the value on specific record (which is on loop) not
       * on the current record. ISSUE_NUMBER : #4013
       */

      String prop = dsAlias + "_RecordIndex";
      Object inLoop;
      Object index;
      if (props instanceof Record) {
        inLoop = ((Record) props).get("loop");
        index = ((Record) props).get(prop);
      } else {
        inLoop = JsHelper.getObjectProperty(props, "loop");
        index = JsHelper.getObjectProperty(props, prop);
      }
      if (inLoop != null && "true".equals(inLoop.toString())) {
        if (index != null) {
          r = store.getRecordAt((double) index);
        }
      }
    }
    if (r != null) {
      return r.get(attr);
    }
    return null;
  }

  public PlatformContext getPlatformContext() {
    return platform;
  }

  @Override
  public boolean isServer() {
    return false;
  }

  @Override
  public Object resolveVariable(String variable) {
    return ExpressionContext.resolveVariable(variable, platform, record, props);
  }

  @Override
  public String formateDate(Object d, String format) {
    String date = null;
    if (d != null) {
      date = d.toString();
    }
    if (date == null || date.trim() == "") {
      return null;
    }
    return Platform.get().formatDate(date, format);
  }

  @Override
  public String addDate(Object date, Object diff, String mode) {

    if (!(date instanceof String)) {
      throw new ExpressionException("First parameter of dateAdd must be a json date string!");
    }
    if (!(diff instanceof Number)) {
      throw new ExpressionException("Second parameter of dateAdd must be a number!");
    }
    return IOReactAPI.getIO().dateAdd((String) date, ((Number) diff).doubleValue(),
            mode);
  }

  @Override
  public Double diffDate(Object from, Object to, String mode) {
    if (!(from instanceof String)) {
      throw new ExpressionException("First parameter of dateDiff must be a json date string!");
    }
    if (!(to instanceof String)) {
      throw new ExpressionException("Second parameter of dateDiff must be a json date string!");
    }
    return IOReactAPI.getIO().dateDiff(from.toString(), to.toString(),
            mode);
  }
}