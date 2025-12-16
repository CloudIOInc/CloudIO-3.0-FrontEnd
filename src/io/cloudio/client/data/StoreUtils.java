
package io.cloudio.client.data;

import static io.cloudio.client.metadata.records.MetaProps.autoQuery;
import static io.cloudio.client.metadata.records.MetaProps.cacheResults;
import static io.cloudio.client.metadata.records.MetaProps.categoryAttribute;
import static io.cloudio.client.metadata.records.MetaProps.categoryKeyAttribute;
import static io.cloudio.client.metadata.records.MetaProps.defaultWhereClause;
import static io.cloudio.client.metadata.records.MetaProps.deleteAllowed;
import static io.cloudio.client.metadata.records.MetaProps.executeCountSql;
import static io.cloudio.client.metadata.records.MetaProps.executeDistinctSql;
import static io.cloudio.client.metadata.records.MetaProps.function;
import static io.cloudio.client.metadata.records.MetaProps.insertAllowed;
import static io.cloudio.client.metadata.records.MetaProps.keyAttribute;
import static io.cloudio.client.metadata.records.MetaProps.labelAttribute;
import static io.cloudio.client.metadata.records.MetaProps.maxRows;
import static io.cloudio.client.metadata.records.MetaProps.orderByClause;
import static io.cloudio.client.metadata.records.MetaProps.parentDataSource;
import static io.cloudio.client.metadata.records.MetaProps.remoteFilter;
import static io.cloudio.client.metadata.records.MetaProps.showClusters;
import static io.cloudio.client.metadata.records.MetaProps.updateAllowed;
import static io.cloudio.client.metadata.records.MetaProps.valueAttribute;
import static io.cloudio.client.metadata.records.MetaProps.xAxisValueAttribute;
import static io.cloudio.client.metadata.records.MetaProps.yAxisValueAttribute;
import static io.cloudio.client.metadata.records.MetaProps.zAxisValueAttribute;

import com.google.gwt.user.client.Timer;

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;
import io.cloudio.client.utils.IOCommonUtils;
import jsinterop.annotations.JsIgnore;

public class StoreUtils {

  public static AbstractDataStore getDataStoreInstance(String dataSource, String dataSourceAlias) {
    if (InternetService.isOfflineMode()) {
      return OfflineDataStore.get(dataSource, dataSourceAlias);
    }
    return OnlineDataStore.get(dataSource, dataSourceAlias);
  }

  public static AbstractJSONStore getJSONStoreInstance(String dataSource, String dataSourceAlias) {
    if (InternetService.isOfflineMode() && OfflineJSONStore.isOfflineJSONStore(dataSource, dataSourceAlias)) {
      return OfflineJSONStore.get(dataSource, dataSourceAlias);
    }
    return OnlineJSONStore.get(dataSource, dataSourceAlias);
  }

  public static String getRoleCode() {
    String roleCode = Session.get().getValue("roleCode");
    if (roleCode == null && IOReactAPI.getIO().getStateService().current() != null) {
      JsStringMap md = JsHelper.getObjectProperty(IOReactAPI.getIO().getStateService().current(), "md");
      if (md != null) {
        return JsHelper.getObjectProperty(md, "roleCode");
      }
    }
    return roleCode;
  }

  public static boolean isStoreRecreationRequired(Map<Object> oldMd, Map<Object> newMd) {
    if (!IOCommonUtils.isEqual(defaultWhereClause(oldMd), defaultWhereClause(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(orderByClause(oldMd), orderByClause(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(autoQuery(oldMd), autoQuery(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(parentDataSource(oldMd), parentDataSource(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(insertAllowed(oldMd), insertAllowed(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(updateAllowed(oldMd), updateAllowed(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(deleteAllowed(oldMd), deleteAllowed(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(maxRows(oldMd), maxRows(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(remoteFilter(oldMd), remoteFilter(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(cacheResults(oldMd), cacheResults(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(executeCountSql(oldMd), executeCountSql(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(executeDistinctSql(oldMd), executeDistinctSql(newMd))) {
      return true;
    }
    return false;
  }

  public static boolean isRequeryRequired(Map<Object> oldMd, Map<Object> newMd) {

    if (!IOCommonUtils.isEqual(function(oldMd), function(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(keyAttribute(oldMd), keyAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(labelAttribute(oldMd), labelAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(categoryKeyAttribute(oldMd), categoryKeyAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(categoryAttribute(oldMd), categoryAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(valueAttribute(oldMd), valueAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(xAxisValueAttribute(oldMd), xAxisValueAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(yAxisValueAttribute(oldMd), yAxisValueAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(zAxisValueAttribute(oldMd), zAxisValueAttribute(newMd))) {
      return true;
    } else if (!IOCommonUtils.isEqual(showClusters(oldMd), showClusters(newMd))) {
      return true;
    }
    return false;
  }

  // Gets the store by path. Here path is combination of pageState and
  // dataSource alias name. e.g. if state is "app.sc.po" and alias is "xyz" then
  // path will be [app, sc, po, xyz].
  @JsIgnore
  public static AbstractDataStore getStoreByPath(final Map<Object> dataStoreCache,
          List<Object> path) {
    AbstractDataStore store = dataStoreCache.getIn(path.push(AbstractDataStore.STORE_KEY));
    if (store == null && path.size > 1) {
      int i = (int) (path.size - 2);
      return getStoreByPath(dataStoreCache, path.delete(i));
    }
    return store;
  }

  @JsIgnore
  public static String getDataSouceAliasName(String dataSource, String dataSourceAlias) {
    if (dataSourceAlias == null) {
      dataSourceAlias = dataSource;
    } else {
      dataSourceAlias = dataSourceAlias.trim();
    }
    return dataSourceAlias;
  }

  public static <T> T nvl(T o1, T o2) {
    return o1 == null ? o2 : o1;
  }

  @JsIgnore
  public static List<Object> getPath(String stateName) {
    List<Object> path = Immutable.List();
    if (stateName != null) {
      if (stateName.endsWith("_")) {
        // This is for abstract page. Some time we are getting state with '_' in
        // the end. e.g. 'app.sc' and 'app.sc_'
        stateName = stateName.substring(0, stateName.length() - 1);
      }
      for (String s : stateName.split("\\.")) {
        path = path.push(s);
      }
    }
    return path;
  }

  @JsIgnore
  public static List<Object> getPath(String dataSource, String dataSourceAlias, String stateName) {
    List<Object> path = getPath(stateName);
    String dataSourceAliasName = getDataSouceAliasName(dataSource, dataSourceAlias);
    if (dataSourceAliasName != null && dataSourceAliasName.contains(".")) {
      for (String s : dataSourceAliasName.split("\\.")) {
        path = path.push(s);
      }
    } else {
      path = path.push(dataSourceAliasName);
    }
    return path;
  }

  public static Array<String> getSelectAttributesFromMapping(String lovMaping) {
    Array<String> attrs = null;
    if (lovMaping != null) {
      attrs = JsArray.create();
      lovMaping = lovMaping.replace(" ", "");
      String[] lovMaps = lovMaping.split(",");

      for (String lovMap : lovMaps) {
        String selectAttr = null;
        String[] mapAttrs = lovMap.split("<");
        if (mapAttrs.length == 2) {
          selectAttr = mapAttrs[1];
        } else if (mapAttrs.length == 3 && "@".equals(mapAttrs[0].trim())) {
          selectAttr = mapAttrs[2];
        }
        if (selectAttr != null) {
          attrs.push(selectAttr);
        }
      }
    }
    return attrs;
  }

  public static void cancelOfflineQueryThresholdTimer(Timer thresholdTracker, boolean showInfo) {
    if (thresholdTracker != null) {
      if (showInfo) {
        Platform.get().showError("Info", "It seems your internet connection is slow, you can switch to offline mode");
      }
      thresholdTracker.cancel();
    }
  }

  public static Timer startOfflineQueryThresholdTimer() {
    Object enableOfflineStorage = Platform.get().getProfileValue("ENABLE_OFFLINE_STORAGE");
    if (enableOfflineStorage != null && "Y".equals((String) enableOfflineStorage)) {
      Object offlineQueryThreshold = Platform.get().getProfileValue("OFFLINE_QUERY_THRESHOLD");
      if (offlineQueryThreshold == null)
        return null;
      int _offlineQueryThreshold = Integer.valueOf((String) offlineQueryThreshold);
      if (_offlineQueryThreshold > 0) {
        Timer thresholdTracker = new Timer() {
          @Override
          public void run() {
            cancelOfflineQueryThresholdTimer(this, true);
          }
        };
        thresholdTracker.schedule(_offlineQueryThreshold * 1000);
        return thresholdTracker;
      }
    }
    return null;
  }

}
