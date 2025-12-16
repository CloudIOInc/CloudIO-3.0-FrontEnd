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

package io.cloudio.client.immutablejs;

import static io.cloudio.client.metadata.records.MetaProps.dataSource;
import static io.cloudio.client.metadata.records.MetaProps.dataSourceAlias;
import static io.cloudio.client.metadata.records.MetaProps.hasDataSource;
import static io.cloudio.client.metadata.records.MetaProps.isFixedLeft;
import static io.cloudio.client.metadata.records.MetaProps.isFixedRight;
import static io.cloudio.client.metadata.records.MetaProps.itemId;
import static io.cloudio.client.metadata.records.MetaProps.itemType;
import static io.cloudio.client.metadata.records.MetaProps.pageState;
import static io.cloudio.client.metadata.records.MetaProps.useExistingDataSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import com.google.gwt.core.client.Scheduler;
import com.google.gwt.core.client.Scheduler.ScheduledCommand;

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.client.collections.JsStringMap;
import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.Console;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.Record;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.metadata.records.MetaConstants;
import io.cloudio.client.metadata.records.MetaUtil;
import io.cloudio.client.utils.IOCommonUtils;
import io.cloudio.shared.IOException;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsType;

@JsType(isNative = true, name = "Map", namespace = "Immutable")
public class MetadataStore extends Map<Object> {
  @JsOverlay
  private static final String FOCUS_ITEM_ID = "focusItemId";
  @JsOverlay
  private static final String FOCUS_SEQUENCE = "focusSequence";
  @JsOverlay
  private static final String FOCUSED = "focused";
  @JsOverlay
  private static final String TRANSIENT = "$transient";
  @JsOverlay
  private static HashMap<String, ArrayList<Array>> storePathMap = new HashMap<String, ArrayList<Array>>();

  @JsOverlay
  private final static Map<Object> checkAndCreateStore(Map<Object> md, Array path, String pageState,
          PlatformContext platform) {
    if (hasDataSource(md)) {
      AbstractDataStore store = AbstractDataStore.getStoreForItemData(md, true, pageState, null, platform);
    }
    return md;
  }

  @JsOverlay
  public static final Map<Object> fromSubJson(JsPlainObj json, PlatformContext platform) {
    Map<Object> subMd = IOReactAPI.getIO().fromJS(json, (key, value, path) -> {
      if (Immutable.isIndexed(value)) {
        return value.toList();
      } else {
        Map<Object> md = value.toMap();
        if (itemId(md) == null) {
          md = md.set("itemId", IOReactAPI.getIO().uuid());
        }
        if (itemType(md) == null) {
          md = md.set("itemType", "io.Unknown");
        }
        if (md.has(FOCUSED)) {
          md = md.delete(FOCUSED);
        }
        // TODO: Shall we pass current state here?
        md = checkAndCreateStore(md, path, null, platform);
        if (!md.has("children")) {
          md = md.set("children", Immutable.List());
        }
        return md;
      }
    });
    return subMd;
  }

  @JsOverlay
  public static final MetadataStore fromJson(JsPlainObj json, StringMap<Object> pageRecord, PlatformContext platform) {
    Map<List<Object>> pathMap;
    StringMap<Array> map = JsStringMap.create();
    StringMap<String> routeMap = JsStringMap.create();
    StringMap<String> idToRouteMap = JsStringMap.create();
    json = JsPlainObj.$jsPlainObj("itemId", "$ROOT$", "version", 0, "itemType", "ROOT", "root", json, "pathMap",
            new JsPlainObj(), "routeMap", new JsPlainObj(), "idToRouteMap", new JsPlainObj(), "data", new JsPlainObj());
    MetadataStore metadataStore = IOReactAPI.getIO().fromJS(json, (key, value, path) -> {
      if (Immutable.isIndexed(value)) {
        return value.toList();
      } else {
        String id = value.get("itemId");
        if (id != null) {
          map.put(id, path);
        }
        Map<Object> md = value.toMap();
        if (md.has(FOCUSED)) {
          md = md.delete(FOCUSED);
        }
        String currentPageState = null;
        if (pageRecord != null) {
          currentPageState = (String) pageRecord.get("pageState");
        }
        md = checkAndCreateStore(md, path, currentPageState, platform);

        String itemType = itemType(md);
        String pageState = pageState(md);
        if ("io.UIView".equals(itemType) && pageState != null) {
          routeMap.put(pageState, id);
          idToRouteMap.put(id, pageState);
        }

        if (!md.has("children")) {
          md = md.set("children", Immutable.List());
        }
        return md;
      }
    });
    if (pageRecord != null) {
      Array array = JsArray.create("_page");
      map.put("_page", array);
      metadataStore = metadataStore.set("_page", pageRecord);
    }
    pathMap = Immutable.fromJS(map);
    metadataStore = metadataStore.set("pathMap", pathMap);
    metadataStore = metadataStore.set("routeMap", Immutable.fromJS(routeMap));
    metadataStore = metadataStore.set("idToRouteMap", Immutable.fromJS(idToRouteMap));
    // UNKNOWN ISSUE: getting error when calling getFirstNavigableField at a
    // later point if we comment the below line
    // Map field =
    // metadataStore.getFirstNavigableField(metadataStore.rootData());
    // if (field != null && itemId(field) != null) {
    // metadataStore = metadataStore.withMutations(s -> goToWithMutation(s,
    // itemId(field)));
    // }
    return metadataStore;
  }

  private MetadataStore() {
  }

  @JsOverlay
  private final static void ensureVisibleWithMutation(MetadataStore metadataStore, String itemId) {
    // // Console.log("ensureVisible " + itemId + version + ", version:" +
    // version);

    List<Object> path = metadataStore.pathMap().get(itemId);
    if (path == null) {
      Console.error("Missing path for " + itemId);
      return;
    }
    ensureVisibleInWithMutation(metadataStore, path, itemId);
  }

  @JsOverlay
  private final static void ensureVisibleInWithMutation(MetadataStore metadataStore, List<Object> path, String itemId) {
    if (path == null || path.size == 0) {
      return;
    }
    Object mapOrList = metadataStore.getIn(path);
    if (!Immutable.isKeyed(mapOrList)) {
      ensureVisibleInWithMutation(metadataStore, path.pop(), itemId);
      return;
    }
    Map<Object> itemData = (Map<Object>) mapOrList;
    if ("io.TabItem".equals(itemType(itemData))) {
      // // Console.log("ensureVisible " + itemData.print() + ", version:" +
      // version);
      metadataStore.setIn(path.push("activeItemId"), itemId);
      metadataStore.setIn(path.pop().pop().push("activeTabId"), itemId(itemData));
    }
    ensureVisibleInWithMutation(metadataStore, path.pop(), itemId);
  }

  @JsOverlay
  private String focusItemId() {
    return get(FOCUS_ITEM_ID);
  }

  @JsOverlay
  public final Map<Object> getDataSourceParent(String itemId) {
    return getDataSourceParentAtPath(pathMap().get(itemId));
  }

  @JsOverlay
  private final AbstractDataStore getDataSourceParentStore(Map itemData, PlatformContext context) {
    AbstractDataStore store = null;
    Map<Object> parentDs = getDataSourceParent(itemId(itemData));
    if (parentDs != null) {
      store = context.getStoreForItemData(parentDs);
    }
    return store;
  }

  @JsOverlay
  public final String getItemDataSource(String itemId) {
    Map<Object> dsItem = getDataSourceParentAtPath(pathMap().get(itemId));
    if (dsItem != null) {
      return dataSource(dsItem, getPageState());
    }
    return null;
  }

  @JsOverlay
  public final Map<Object> getDataSourceParentAtPath(List<Object> path) {
    if (path == null || path.size == 0) {
      return null;
    }
    Object mapOrList = getIn(path);
    if (Immutable.isKeyed(mapOrList) && dataSource(((Map<Object>) mapOrList), getPageState()) != null) {
      return (Map<Object>) mapOrList;
    }
    return getDataSourceParentAtPath(path.pop());
  }

  @JsOverlay
  final Map<Object> item(String itemId) {
    List<Object> path = pathMap().get(itemId);
    if (path == null || path.size == 0) {
      return null;
    }
    return getIn(path);
  }

  @JsOverlay
  final List<Object> itemPath(String itemId) {
    return pathMap().get(itemId);
  }

  @JsOverlay
  static final boolean isSamePath(List<Object> path1, List<Object> path2) {
    return path1.equals(path2);
  }

  @JsOverlay
  final boolean hasItem(String itemId) {
    List<Object> path = pathMap().get(itemId);
    if (path == null || path.size == 0) {
      return false;
    }
    return hasIn(path);
  }

  @JsOverlay
  protected final Record getRecord(AbstractDataStore store, Double row) {
    if (store == null) {
      return null;
    }
    Record r = null;
    if (row != null && store.size() > row.doubleValue()) {
      r = store.getRecordAt(row.doubleValue());
    } else {
      r = store.getCurrentRecord();
    }
    return r;
  }

  @JsOverlay
  public final Map<Object> getFirstNavigableField(Map<Object> itemData, Double row, PlatformContext platform) {
    // We are getting UNKNOWN issue while calling getFirstNavigableField()
    // method recursively.So added getFirstNavigableFieldInternal.
    return getFirstNavigableFieldInternal(itemData, row, platform);
  }

  @JsOverlay
  public final Map<Object> getFirstNavigableFieldInternal(Map<Object> itemData, Double row, PlatformContext platform) {
    if (MetaUtil.get().isNavigable(itemType(itemData))) {
      AbstractDataStore store = getDataSourceParentStore(itemData, platform);
      Record record = getRecord(store, row);
      if (store != null && IOReactAPI.getIO().isEditable(platform, store, record, itemData)
              && platform.isItemVisible(itemData, record, true)) {
        return itemData;
      }
    }
    Map<Object> x = null;
    if (itemData.children() != null && itemData.children().size > 0) {
      List<Map<Object>> children = itemData.children();
      if (MetaConstants.IOGrid.equals(itemType(itemData))) {
        List<Map<Object>> leftFixedColumns = itemData.children()
                .filter((column, i) -> isFixedLeft(column));
        List<Map<Object>> rightFixedColumns = itemData.children()
                .filter((column, i) -> isFixedRight(column));
        List<Map<Object>> middleColumns = itemData.children()
                .filter((column, i) -> (!isFixedLeft(column) && !isFixedRight(column)));
        children = leftFixedColumns.concat(middleColumns).concat(rightFixedColumns);
      }
      for (int i = 0; i < children.size; i++) {
        x = getFirstNavigableFieldInternal(children.get(i), row, platform);
        if (x != null) {
          break;
        }
      }
    }
    return x;
  }

  @JsOverlay
  private final Map getLastNavigableField(Map itemData) {
    if (MetaUtil.get().isNavigable(itemType(itemData))) {
      return itemData;
    }
    Map x = null;
    if (itemData.children() != null && itemData.children().size > 0) {
      for (double i = itemData.children().size - 1; i >= 0; i--) {
        x = getLastNavigableField((Map) itemData.children().get(i));
        if (x != null) {
          break;
        }
      }
    }
    return x;
  }

  @JsOverlay
  public final static void goToWithMutation(MetadataStore metadataStore, String itemId) {
    // Console.log("goto " + itemId + ", version:" + metadataStore.version());
    List<Object> path = metadataStore.pathMap().get(itemId);
    if (path == null || path.size == 0 || metadataStore.rootData() == null) {
      Console.error("Missing path for " + itemId);
      return;
    }

    Map itemData = metadataStore.getIn(path);
    if (itemData == null) {
      Console.error("Invalid path " + path.toString() + " for " + itemId);
      return;
    }
    if ("io.TabItem".equals(itemType(itemData))) {
      /*
       * Map field = metadataStore.getFirstNavigableField(itemData); if (field
       * != null && itemId(field) != null) { goToWithMutation(metadataStore,
       * itemId(field)); return; }
       */
    }
    if (metadataStore.focusItemId() != null) {
      String oldItemId = metadataStore.focusItemId();
      List<Object> oldPath = metadataStore.pathMap().get(oldItemId);
      if (oldPath != null) {
        // Console.log("Clearing focused- of " + oldItemId + " " +
        // pathToString(metadataStore, oldPath) + ", version:" +
        // metadataStore.version());
        if (metadataStore.hasIn(oldPath)) {
          metadataStore.setIn(oldPath.push(TRANSIENT).push(FOCUSED), false);
        } else {
          Console.error("Missing " + oldItemId);
        }
      }
    }

    // Console.log("Setting focused- to " + itemId + " " +
    // pathToString(metadataStore, path) + ", version:" +
    // metadataStore.version());
    Double globalFocusSequence = IOReactAPI.getIO().getGlobalFocusSequence();
    metadataStore.setIn(path.push(TRANSIENT).push(FOCUSED), true);
    metadataStore.setIn(path.push(TRANSIENT).push(FOCUS_SEQUENCE), globalFocusSequence);
    metadataStore.set(FOCUS_ITEM_ID, itemId);
    ensureVisibleWithMutation(metadataStore, itemId);
  }

  @JsOverlay
  public final static void goToFirstFieldWithMutation(MetadataStore metadataStore, String parentItemId, Double row,
          PlatformContext platform) {
    // Console.log("goto " + itemId + ", version:" + metadataStore.version());
    List<Object> path = metadataStore.pathMap().get(parentItemId);
    if (path == null || path.size == 0 || metadataStore.rootData() == null) {
      Console.error("Missing path for " + parentItemId);
      return;
    }
    Map<Object> itemData = metadataStore.getIn(path);
    if (itemData == null) {
      Console.error("Invalid path " + path.toString() + " for " + parentItemId);
      return;
    }

    Map<Object> field = metadataStore.getFirstNavigableField(itemData, row, platform);
    if (field != null && itemId(field) != null) {
      if (row != null) {
        AbstractDataStore store = metadataStore.getDataSourceParentStore(field, platform);
        if (store != null) {
          store.setCurrentRecordIndex(row.doubleValue());
        }
      }
      goToWithMutation(metadataStore, itemId(field));
      return;
    }
  }

  @JsOverlay
  static final boolean isParentChild(MetadataStore metadataStore, String parent, String child) {
    final List<Object> parentPath = metadataStore.pathMap().get(parent);
    final List<Object> childPath = metadataStore.pathMap().get(child);
    return parentPath.size < childPath.size && childPath.take(parentPath.size).equals(parentPath);
  }

  @JsOverlay
  static final boolean isDirectChild(MetadataStore metadataStore, String parent, String child) {
    final List<Object> parentPath = metadataStore.pathMap().get(parent);
    final List<Object> childPath = metadataStore.pathMap().get(child);
    return parentPath.size < childPath.size && childPath.pop().pop().equals(parentPath);
  }

  @JsOverlay
  static final String getParentItemId(MetadataStore metadataStore, String child) {
    final List<Object> childPath = metadataStore.pathMap().get(child);
    if (childPath != null && childPath.size >= 3) {
      List<Object> parentPath = childPath.pop().pop();
      String parentItemId = metadataStore.getIn(parentPath.push("itemId"));
      if (parentItemId != null && parentItemId.equals(child)) {
        return null;
      }
      return parentItemId;
    } else {
      return null;
    }
  }

  @JsOverlay
  static final Map<Object> findParentOfType(MetadataStore metadataStore, String child, String parentType) {
    final List<Object> childPath = metadataStore.pathMap().get(child);
    return findParentOfTypeInternal(metadataStore, childPath, parentType);
  }

  @JsOverlay
  private static final Map<Object> findParentOfTypeInternal(MetadataStore metadataStore, List<Object> childPath,
          String parentType) {
    if (childPath != null && childPath.size >= 3) {
      List<Object> parentPath = childPath.pop().pop();
      Map<Object> parent = metadataStore.getIn(parentPath);
      if (parentType.equals(itemType(parent))) {
        return parent;
      } else {
        return findParentOfTypeInternal(metadataStore, parentPath, parentType);
      }
    } else {
      return null;
    }
  }

  @JsOverlay
  public static final Map<Object> findParent(MetadataStore metadataStore, String child,
          FilterCallback<Map<Object>> filterFn) {
    final List<Object> childPath = metadataStore.pathMap().get(child);
    return findParentInternal(metadataStore, childPath, filterFn);
  }

  @JsOverlay
  private static final Map<Object> findParentInternal(MetadataStore metadataStore, List<Object> childPath,
          FilterCallback<Map<Object>> filterFn) {
    if (childPath != null && childPath.size >= 3) {
      List<Object> parentPath = childPath.pop().pop();
      Map<Object> parent = metadataStore.getIn(parentPath);
      if (filterFn.filter(parent)) {
        return parent;
      } else {
        return findParentInternal(metadataStore, parentPath, filterFn);
      }
    } else {
      return null;
    }
  }

  @JsOverlay
  static final String getPreviousItemId(MetadataStore metadataStore, String itemId) {
    final List<Object> childPath = metadataStore.pathMap().get(itemId);
    if (childPath.size >= 3) {
      double idx = ((Number) childPath.last()).doubleValue();
      if (idx > 0) {
        List<Object> parentPath = childPath.pop().push(idx - 1);
        return metadataStore.getIn(parentPath.push("itemId"));
      } else {
        List<Object> parentPath = childPath.pop().pop();
        return metadataStore.getIn(parentPath.push("itemId"));
      }
    } else {
      return null;
    }
  }

  @JsOverlay
  static final String getNextItemId(MetadataStore metadataStore, String itemId, boolean noChild) {
    if (itemId == null)
      return null;
    final List<Object> childPath = metadataStore.pathMap().get(itemId);

    if (!noChild && metadataStore.hasIn(childPath.push("children").push(0d))) {
      return metadataStore.getIn(childPath.push("children").push(0d).push("itemId"));
    }

    double idx = ((Number) childPath.last()).doubleValue();
    if (idx < ((List) metadataStore.getIn(childPath.pop())).size - 1) {
      List<Object> parentPath = childPath.pop().push(idx + 1);
      return metadataStore.getIn(parentPath.push("itemId"));
    } else {

      return getNextItemId(metadataStore, getParentItemId(metadataStore, itemId), true);
    }
  }

  @JsOverlay
  public final MetadataStore addItems(Array<Map<Object>> mds, Object[] params,
          PlatformContext platform) {
    MetadataStore s = withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        addItemsWithMutation(collection, mds, params, platform);
      }
    });
    return s;
  }

  @JsOverlay
  private static final void addItemsWithMutation(final MetadataStore metadataStore, Array<Map<Object>> items,
          final Object[] params, PlatformContext platform) {

    final String target = (String) params[0];
    final boolean before = "before".equals(params[1]);
    final String child = (String) params[2];

    if (metadataStore.pathMap().get(target) == null) {
      Console.error("Missing path for " + target);
      return;
    }
    String pageState = metadataStore.getPageState();
    // get the updated target path after deleting the source
    final List<Object> tPath = metadataStore.pathMap().get(target).push("children");

    List tParent = metadataStore.getIn(tPath);
    if (tParent == null) {
      tParent = Immutable.List();
      metadataStore.setIn(tPath, tParent);
    }
    int idx = 0;
    if (!target.equals(child)) {
      final List<Object> childPath = metadataStore.pathMap().get(child);
      idx = ((Number) childPath.last()).intValue();
      if (!before) {
        idx += 1;
      }
    }
    for (int i = 0; i < items.getLength(); i++) {
      Map<Object> sourceItemData = items.get(i);
      if (!sourceItemData.has("children")) {
        sourceItemData = sourceItemData.set("children", Immutable.List());
      }
      if (hasDataSource(sourceItemData)) {
        sourceItemData = checkAndCreateStore(sourceItemData, tPath.push(0).toJSON(), pageState, platform);
      }
      tParent = tParent.insert(idx, sourceItemData);
      idx++;
    }

    MetadataStore ss = metadataStore.setIn(tPath, tParent);
    if (ss != metadataStore) {
      Console.error("Store mutation failed!");
    }

    tParent.forEach(new ListForEachCallback<Map<Object>>() {
      @Override
      public boolean forEach(Map<Object> value, double key) {
        if (value != null) {
          final List<Object> path = tPath.push(key);
          metadataStore.setPathWithMutation(itemId(value), path);
          metadataStore.updateChildPathsWithMutations(value, path, null);
        }
        return true;
      }
    });

    // if (targetParent != sourceParent) {
    // pageData = pageData.setIn(sp, newSourceParent);
    // }
    if (items.getLength() > 0) {
      goToWithMutation(metadataStore, itemId(items.get(0)));
    }

  }

  @JsOverlay
  private static final void addWithMutation(final MetadataStore metadataStore, Map<Object> sourceItemData,
          final Object[] params, PlatformContext platform) {

    final String target = (String) params[0];
    final boolean before = "before".equals(params[1]);
    final boolean insideLast = "insideLast".equals(params[1]);
    final String child = (String) params[2];
    // final boolean ghost = params.length > 3 && "ghost".equals((String)
    // params[3]);

    // Console.log("move " + source + " to " + target + ", version:" + version);

    if (metadataStore.pathMap().get(target) == null) {
      Console.error("Missing path for " + target);
      return;
    }

    if (!sourceItemData.has("children")) {
      sourceItemData = sourceItemData.set("children", Immutable.List());
    }

    // get the updated target path after deleting the source
    final List<Object> tPath = metadataStore.pathMap().get(target).push("children");

    List tParent = metadataStore.getIn(tPath);
    if (tParent == null) {
      tParent = Immutable.List();
      metadataStore.setIn(tPath, tParent);
    }

    // Console.log("Adding " + itemId(sourceItemData) + " -> " +
    // pathToString(metadataStore, tPath));

    String pageState = metadataStore.getPageState();
    if (hasDataSource(sourceItemData)) {
      sourceItemData = checkAndCreateStore(sourceItemData, tPath.push(0).toJSON(), pageState, platform);
    }

    int idx = 0;

    if (!target.equals(child)) {
      final List<Object> childPath = metadataStore.pathMap().get(child);
      idx = ((Number) childPath.last()).intValue();
      if (!before) {
        idx += 1;
      }
    } else if (insideLast) {
      idx = (int) tParent.size;
    }

    tParent = tParent.insert(idx, sourceItemData);
    MetadataStore ss = metadataStore.setIn(tPath, tParent);
    if (ss != metadataStore) {
      Console.error("Store mutation failed!");
    }

    tParent.forEach(new ListForEachCallback<Map<Object>>() {
      @Override
      public boolean forEach(Map<Object> value, double key) {
        if (value != null) {
          final List<Object> path = tPath.push(key);
          metadataStore.setPathWithMutation(itemId(value), path);
          metadataStore.updateChildPathsWithMutations(value, path, null);
        }
        return true;
      }
    });

    // if (targetParent != sourceParent) {
    // pageData = pageData.setIn(sp, newSourceParent);
    // }

    goToWithMutation(metadataStore, itemId(sourceItemData));
  }

  @JsOverlay
  private static final String pathToString(final MetadataStore metadataStore, List<Object> path) {
    if (path == null) {
      return "[]";
    }
    List<Object> result = Immutable.List();
    Object md;
    List<Object> parentPath;
    while (path.size > 0) {
      md = metadataStore.getIn(path);
      if (Immutable.isKeyed(md)) {
        if (path.size > 2) {
          // children
          parentPath = path.pop().pop();
          result = result.insert(0, itemId((Map<Object>) metadataStore.getIn(parentPath)) + "[" + path.last() + "]");
          path = parentPath;
        } else {
          path = path.pop();
        }
      } else {
        path = path.pop();
      }
    }
    return result.toString().replace("\"", "");
  }

  @JsOverlay
  private static final void deleteChildrenWithMutation(final MetadataStore metadataStore,
          Map<Object> item,
          PlatformContext platform) {
    metadataStore.deleteItemChildrenWithMutation(item, platform);
    Scheduler.get().scheduleDeferred(new ScheduledCommand() {
      @Override
      public void execute() {
        Platform.get().current().selectItemInDesigner(itemId(item), true);
      }
    });
  }

  @JsOverlay
  private final void deleteItemChildrenWithMutation(final Map<Object> md, PlatformContext platform) {
    List<Map<Object>> children = md.get("children");
    if (children != null) {
      children.forEach((child, index) -> {
        deleteItemPathWithMutation(child, platform);
        return true;
      });
    }
    updateMetadataWithMutation(itemId(md), "children", new List());
  }

  @JsOverlay
  private void deleteItemPathWithMutation(final Map<Object> md, PlatformContext platform) {
    if (hasDataSource(md)) {
      AbstractDataStore.removeStore(md, platform.getPageState());
    }
    this.removeItemPathWithMutation(itemId(md));
    List<Map<Object>> children = md.get("children");
    if (children != null) {
      children.forEach((child, index) -> {
        deleteItemPathWithMutation(child, platform);
        return true;
      });
    }
  }

  @JsOverlay
  private static final void deleteWithMutation(final MetadataStore metadataStore,
          final String source,
          PlatformContext platform) {
    // // Console.log("move " + source + " to " + target + ", version:" +
    // version);
    // String source = metadataStore.getDragSource();
    // String target = metadataStore.getDragTarget();
    final List<Object> sourcePath = metadataStore.pathMap().get(source);
    if (sourcePath == null) {
      Console.error("Missing path for " + source);
      return;
    }

    // Console.log("Deleting " + source + " from " + pathToString(metadataStore,
    // sourcePath));

    final List<Object> sp = sourcePath.pop();
    final List<Map<Object>> sourceParent = metadataStore.getIn(sp);

    double sourceIndex = JsHelper.unsafeCastAsInt(sourcePath.last());

    final Map<Object> sourceItemData = metadataStore.getIn(sourcePath);
    metadataStore.deleteItemPathWithMutation(sourceItemData, platform);

    metadataStore.deleteIn(sourcePath);
    List newSourceParent;
    Object newSourceParentObj = metadataStore.getIn(sp);
    if (!(newSourceParentObj instanceof List)) {
      Console.log(sp.toJS());
      Console.log(newSourceParentObj);
    }
    newSourceParent = (List) newSourceParentObj;

    newSourceParent.forEach(new ListForEachCallback<Map<Object>>() {
      @Override
      public boolean forEach(Map<Object> value, double key) {
        if (value != null) {
          metadataStore.setPathWithMutation(itemId(value), sp.push(key));
          metadataStore.updateChildPathsWithMutations(value, sp.push(key), null);
        }
        return true;
      }
    });

    if (sourceIndex + 1 > newSourceParent.size) {
      sourceIndex--;
    }
    List<Object> newPath;
    if (sourceIndex < 0) {
      // no more children... go to parent
      newPath = sp.pop();
    } else {
      newPath = sp.push(sourceIndex);
    }
    Map<Object> newItem = metadataStore.getIn(newPath);
    String itemId = itemId(newItem);
    goToWithMutation(metadataStore, itemId);
    Scheduler.get().scheduleDeferred(new ScheduledCommand() {
      @Override
      public void execute() {
        Platform.get().current().selectItemInDesigner(itemId, true);
      }
    });
  }

  @JsOverlay
  private static final void moveWithMutation(final MetadataStore metadataStore, final String source,
          final Object[] params) {

    final String target = (String) params[0];
    final boolean before = "before".equals(params[1]);
    final String child = (String) params[2];
    final boolean ghost = params.length > 3 && "ghost".equals(params[3]);

    // Console.warn("xxx move " + source + " to " + target);
    // String source = metadataStore.getDragSource();
    // String target = metadataStore.getDragTarget();
    final List<Object> sourcePath = metadataStore.pathMap().get(source);
    if (sourcePath == null || metadataStore.pathMap().get(target) == null) {
      Console.error("Missing path for " + source);
      return;
    }

    // Console.warn("xxx Moving " + source + " from " +
    // pathToString(metadataStore, sourcePath));

    final List<Object> sp = sourcePath.pop();
    final List<Map<Object>> sourceParentList = metadataStore.getIn(sp);

    int sidx = JsHelper.unsafeCastAsInt(sourcePath.last());

    /*
     * metadataStore.setIn(sourcePath.push("dragging"), false); if (ghost) {
     * metadataStore.setIn(sourcePath.push("ghost"), ghost); } else {
     * metadataStore.deleteIn(sourcePath.push("ghost")); }
     */

    final Map<Object> sourceItemData = metadataStore.getIn(sourcePath);

    List<Object> oldTargetPath = metadataStore.pathMap().get(target);
    Object oldTargetParentList = metadataStore.getIn(oldTargetPath.push("children"));

    metadataStore.deleteIn(sourcePath);
    List newSourceParent;
    Object newSourceParentObj = metadataStore.getIn(sp);
    if (!(newSourceParentObj instanceof List)) {
      Console.log(sp.toJS());
      Console.log(newSourceParentObj);
    }
    newSourceParent = (List) newSourceParentObj;
    /*
     * List<Object> targetPath1 = metadataStore.pathMap().get(target);
     * Console.log(targetPath1); Object targetParentList =
     * metadataStore.getIn(targetPath1.push("children"));
     */

    // always update the source path to get the latest index of the target
    // if (oldTargetParentList != sourceParentList) {
    // target parent is different from source parent
    newSourceParent.forEach(new ListForEachCallback<Map<Object>>() {
      @Override
      public boolean forEach(Map<Object> value, double key) {
        if (value != null) {
          metadataStore.setPathWithMutation(itemId(value), sp.push(key));
          metadataStore.updateChildPathsWithMutations(value, sp.push(key), null);
        }
        return true;
      }
    });
    // }

    // get the updated target path after deleting the source
    final List<Object> targetPath = metadataStore.pathMap().get(target);
    // Console.warn(" xxx to " + target + " " + pathToString(metadataStore,
    // targetPath));

    // final List<Object> tp = targetPath.pop();
    final List<Object> tp = targetPath.push("children");
    final List targetParent = metadataStore.getIn(tp);

    List newTargetParent = targetParent;
    if (newTargetParent == null) {
      newTargetParent = Immutable.List();
    }
    // final int idx = JsHelper.unsafeCastAsInt(targetPath.last());
    int idx = 0;

    if (!target.equals(child)) {
      final List<Object> childPath = metadataStore.pathMap().get(child);
      idx = ((Number) childPath.last()).intValue();
      if (!before) {
        idx += 1;
      }
    }

    newTargetParent = newTargetParent.insert(idx, sourceItemData);
    metadataStore.setIn(tp, newTargetParent);

    newTargetParent.forEach(new ListForEachCallback<Map<Object>>() {
      @Override
      public boolean forEach(Map<Object> value, double key) {
        if (value != null) {
          final List<Object> path = tp.push(key);
          metadataStore.setPathWithMutation(itemId(value), path);
          metadataStore.updateChildPathsWithMutations(value, path, value == sourceItemData ? sourcePath : null);
        }
        return true;
      }
    });

    // if (targetParent != sourceParent) {
    // pageData = pageData.setIn(sp, newSourceParent);
    // }

    goToWithMutation(metadataStore, source);
  }

  @JsOverlay
  public final MetadataStore onAction(String action, Map<Object> md, Object[] params, PlatformContext platform) {
    MetadataStore s = withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        onActionWithMutation(collection, action, md, params, platform);
      }
    });
    // Console.log("==================");
    // Console.log(JSON.stringify(this.toJS(), null, 2));
    // Console.log("==================");
    // Console.log(JSON.stringify(s.toJS(), null, 2));
    // Console.log("==================");
    return s;
  }

  @JsOverlay
  public final static MetadataStore deleteChildren(MetadataStore metadataStore, final Map<Object> md,
          final PlatformContext platform) {
    MetadataStore s = metadataStore.withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        deleteChildrenWithMutation(collection, md, platform);
      }
    });
    return s;
  }

  // @JsOverlay
  // public final MetadataStore updateAppData(String itemId, String attr, Object
  // value) {
  // MetadataStore s = withMutations(new WithMutationsCallback<MetadataStore>()
  // {
  // @Override
  // public void doMutaion(MetadataStore collection) {
  // updateAppDataWithMutation(collection, itemId, attr, value);
  // }
  // });
  // return s;
  // }

  @JsOverlay
  public final MetadataStore updateUseExistingDataSourceItems(HashSet<String> itemIds, String dataSourceAlias) {
    MetadataStore s = withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore metadataStore) {
        for (String s : itemIds) {
          final List<Object> sourcePath = metadataStore.pathMap().get(s);
          Map<Object> md = metadataStore.getIn(sourcePath);
          if (md == null || !(useExistingDataSource(md) && dataSourceAlias.equals(dataSourceAlias(md)))) {
            continue;
          }
          List<Object> path = sourcePath.push(TRANSIENT).push("$storeUpdated");
          Double counter = metadataStore.getIn(path);
          if (counter == null) {
            counter = 0d;
          } else {
            ++counter;
          }
          metadataStore.setIn(path, counter);
        }
      }
    });
    return s;
  }

  @JsOverlay
  private final static void onActionWithMutation(MetadataStore metadataStore, String action, Map<Object> md,
          Object[] params, PlatformContext platform) {
    // // Console.log("Action: " + action + " on " + itemId(md) + " with path "
    // +
    // pathMap.get(itemId(md)).toJS() + ", version:" + version);
    switch (action) {
    case "goTo":
      goToWithMutation(metadataStore, itemId(md));
      break;
    case "walkTo":
      walkToWithMutation(metadataStore, itemId(md), ((String) params[0]).charAt(0));
      break;
    case "add":
      addWithMutation(metadataStore, md, params, platform);
      break;
    // case "onDragStart":
    // metadataStore.setIn(metadataStore.pathMap().get(itemId(md)).push("dragging"),
    // true);
    // metadataStore.setDragSource(metadataStore.getIn(metadataStore.pathMap().get(itemId(md))));
    // break;
    case "onDragEnd":
      metadataStore.setIn(metadataStore.pathMap().get(itemId(md)).push("dragging"), false);
      // metadataStore.setDragSource(null);
      // metadataStore.setDragTarget(null);
      break;
    case "move":
      moveWithMutation(metadataStore, itemId(md), params);
      break;
    case "delete":
      deleteWithMutation(metadataStore, itemId(md), platform);
      break;
    // case "setDragTarget":
    // metadataStore.setDragTarget(md);
    // break;
    default:
      Console
              .error("Invalid action " + action + " called on " + itemId(md) + " with params "
                      + Arrays.toString(params));

    }
  }

  // @JsOverlay
  // private static final void updateAppDataWithMutation(MetadataStore
  // metadataStore, String itemId, String attr,
  // Object value) {
  // List<Object> path = metadataStore.pathMap().get(itemId);
  // Map<Object> form = metadataStore.getDataSourceParentAtPath(path);
  // if (form == null) {
  // Console.error("Missing metadataStore for field " + itemId + ". Cannot
  // update " + attr + " with " + value);
  // return;
  // }
  // ArrayList<Array> storePath =
  // MetadataStore.storePathMap.get(dataSource(form));
  // metadataStore.setIn(Immutable.List(storePath.get(0)).push("store").push(attr),
  // value);
  // Map<Object> s =
  // metadataStore.getIn(Immutable.List(storePath.get(0)).push("store"));
  //
  // for (int i = 1; i < storePath.size(); i++) {
  // metadataStore.setIn(Immutable.List(storePath.get(i)).push("store"), s);
  // }
  // }

  @JsOverlay
  private final Map<Object> rootData() {
    return (Map<Object>) get("root");
  }

  @JsOverlay
  private final Map<List<Object>> pathMap() {
    return (Map<List<Object>>) get("pathMap");
  }

  @JsOverlay
  private final Map<String> idToRouteMap() {
    return (Map<String>) get("idToRouteMap");
  }

  @JsOverlay
  private final Map<String> routeMap() {
    return (Map<String>) get("routeMap");
  }

  // @JsOverlay
  // private final Store setDragSource(Map<Object> md) {
  // if (md == null) {
  // // // Console.log("setDragSource null" + ", version:" + version);
  // } else {
  // // // Console.log("setDragSource " + md.print() + ", version:" + version);
  // }
  // return this.set("dragSource", md != null ? itemId(md) : null);
  // }
  //
  // @JsOverlay
  // private final Store setDragTarget(Map<Object> md) {
  // if (md == null) {
  // // // Console.log("null setDragTarget being set " + ", version:" +
  // // version);
  // } else {
  // // // Console.log("setDragTarget " + md.print() + ", version:" + version);
  // }
  // return this.set("dragTarget", md != null ? itemId(md) : null);
  // }

  @JsOverlay
  private final void removeItemPathWithMutation(String itemId) {
    List<Object> keyPath = Immutable.List().push("pathMap").push(itemId);
    // Console.log("removeItemPathWithMutation", itemId, keyPath.toJS());
    this.deleteIn(keyPath);
  }

  @JsOverlay
  private final void setPathWithMutation(String itemId, List<Object> path) {
    List<Object> keyPath = Immutable.List().push("pathMap").push(itemId);
    if (path.size > 40 && Platform.get().isDeveloperMode()) {
      Console.error("Long Path!");
      Console.log("Setting Path: " + itemId + ": " + pathToString(this, pathMap().get(itemId)) + " -> "
              + pathToString(this, path));
    }
    this.setIn(keyPath, path);
  }

  @JsOverlay
  private final void updateChildPathsWithMutations(Map<Object> node, List<Object> path, List<Object> sourcePath) {
    List<Map<Object>> children = node.children();
    if (children != null) {
      children.forEach((value, key) -> {
        String itemId = itemId(value);
        // List<Object> currentPath = this.pathMap().get(itemId);
        // if (sourcePath != null && currentPath.size != sourcePath.size) {
        // currentPath = currentPath.skip(sourcePath.size);
        // currentPath = path.concat(currentPath);
        // } else {
        // if (currentPath == null) {
        List<Object> currentPath = path.push("children").push(key);
        // } else {
        // currentPath = currentPath.skip(path.size);
        // currentPath = path.concat(currentPath);
        // }
        // currentPath = currentPath.merge(path);
        // }
        this.setPathWithMutation(itemId, currentPath);
        this.updateChildPathsWithMutations(value, currentPath, sourcePath);
        return true;
      });
    }
  }

  @JsOverlay
  public final void updateMetadataWithMutation(String itemId, String prop, Object value) {
    List<Object> path = pathMap().get(itemId);
    if (path == null) {
      throw new IOException("Developer Error", "Invalid itemId [" + itemId + "] passed to updateMetadata");
    }
    // Console.log("Updating Metadata " + itemId + "." + prop + " to " +
    // JSON.stringify(value, null, 0));
    path = path.push(prop);
    if (!IOCommonUtils.isEqual(this.getIn(path), value)) {
      setIn(path, value);
      if ("itemId".equals(prop)) {
        updateItemIdWithMutations(itemId, (String) value);
      } else if ("children".equals(prop)) {
        Map<Object> md = this.item(itemId);
        updateChildPathsWithMutations(md, pathMap().get(itemId), null);
      }
    }
  }

  @JsOverlay
  public final static MetadataStore updateMetadata(MetadataStore metadataStore, String itemId, String prop,
          Object value) {
    MetadataStore s = metadataStore.withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        collection.updateMetadataWithMutation(itemId, prop, value);
      }
    });
    return s;
  }

  @JsOverlay
  public final MetadataStore updateMetadataWithPath(Array<String> path, Object value) {
    return this.setWithPath(path, value);
  }

  @JsOverlay
  private final void updateItemIdWithMutations(String oldItemId, String newItemId) {

    if (this.hasItem(newItemId)) {
      throw new IOException("Setup Issue", "Duplicate Item ID [" + newItemId + "]");
    }
    List<Object> keyPath = Immutable.List().push("pathMap").push(oldItemId);
    List<Object> path = this.getIn(keyPath);
    this.deleteIn(keyPath);
    keyPath = Immutable.List().push("pathMap").push(newItemId);
    this.setIn(keyPath, path);

    if (idToRouteMap().has(oldItemId)) {
      String routeState = idToRouteMap().get(oldItemId);
      idToRouteMap().delete(oldItemId);
      idToRouteMap().set(newItemId, routeState);
      routeMap().set(routeState, newItemId);
    }
  }

  @JsOverlay
  public final static MetadataStore mergeMetadata(MetadataStore metadataStore, String itemId, JsPlainObj value) {
    MetadataStore s = metadataStore.withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        collection.mergeMetadataWithMutations(itemId, value);
      }
    });
    return s;
  }

  @JsOverlay
  public final void mergeMetadataWithMutations(String itemId, JsPlainObj value) {
    List<Object> path = pathMap().get(itemId);
    if (path == null) {
      throw new IOException("Developer Error", "Invalid itemId [" + itemId + "] passed to mergeMetadata");
    }
    // Console.log("xxx Updating Metadata " + itemId + " with " +
    // JSON.stringify(value, null, 0));
    Map<Object> md = getIn(path);
    String s = JsHelper.objectProperties(value).find(key -> value.getObj(key) != md.get(key));
    if (s != null) {
      // Console.log(s + " xxx changed from " + md.get(s) + " to " +
      // value.getObj(s));
      if (value.getStr("itemId") != null && !itemId.equals(value.getStr("itemId"))) {
        updateItemIdWithMutations(itemId, value.getStr("itemId"));
      }
      mergeIn(path, value);
      if (value.getObj("children") != null) {
        updateChildPathsWithMutations(this.item(itemId), pathMap().get(itemId), null);
      }
    }
  }

  @JsOverlay
  private final double version() {
    return (double) get("version");
  }

  @JsOverlay
  private final static void walkToWithMutation(MetadataStore metadataStore, String itemId, char direction) {
    List<Object> path = metadataStore.pathMap().get(itemId);
    if (path == null) {
      return;
    }
    Object idx = path.last();
    double i;
    if (idx instanceof Number) {
      i = ((Number) idx).doubleValue();
      List<Map> list = (List<Map>) metadataStore.getIn(path.pop());
      if (direction == 'L' || direction == 'T') {
        i--;
      } else if (direction == 'R' || direction == 'B') {
        i++;
      }
      if (i < 0) {
        i = list.size - 1;
      }
      if (i > list.size - 1) {
        i = 0;
      }
      path = path.pop().push(i);
      goToWithMutation(metadataStore, itemId(((Map) metadataStore.getIn(path))));
    }
  }

  @JsOverlay
  public final Map<Object> fromCopyJsonWithMutation(JsPlainObj json, PlatformContext platform) {
    // Map<List<Object>> pathMap;
    // JsPlainObj map = new JsPlainObj();
    JsPlainObj routeMap = new JsPlainObj();
    JsPlainObj idToRouteMap = new JsPlainObj();

    Map<Object> pmd = IOReactAPI.getIO().fromJS(json, (key, value, path) -> {
      if (Immutable.isIndexed(value)) {
        return value.toList();
      } else {
        String copyItemId = IOReactAPI.getIO().uuid();
        // map.set(itemId, path);
        Map<Object> md = value.toMap();
        md = md.set("itemId", copyItemId);
        String ds = md.get("dataSource");
        boolean useExistingDataSource = "Y".equals(md.get("useExistingDataSource"));
        if (ds == null) {
          ds = md.get("comboDataSource");
        }
        if (ds == null) {
          ds = md.get("lovDataSource");
        }
        if (useExistingDataSource && ds != null) {
          md = md.delete("dataSource");
          md = md.delete("comboDataSource");
          md = md.delete("lovDataSource");
        }
        if (ds != null && ds.trim().length() > 0 && !useExistingDataSource) {
          md = md.set("dataSourceAlias", IOReactAPI.getIO().uuid());
          String pageState = getPageState();
          md = checkAndCreateStore(md, path, pageState, platform);
        }
        String itemType = itemType(md);
        String pageState = pageState(md);
        if ("io.UIView".equals(itemType) && pageState != null) {
          routeMap.set(pageState, copyItemId);
          idToRouteMap.set(copyItemId, pageState);
        }
        if (!md.has("children")) {
          md = md.set("children", Immutable.List());
        }
        return md;
      }
    });

    // this.mergeIn(Immutable.List().push("pathMap"), map);
    this.mergeIn(Immutable.List().push("routeMap"), routeMap);
    this.mergeIn(Immutable.List().push("idToRouteMap"), idToRouteMap);
    return pmd;
  }

  @JsOverlay
  private String getPageState() {
    StringMap<Object> page = get("_page");
    return (String) page.get("pageState");
  }

  @JsOverlay
  public final MetadataStore doPaste(JsPlainObj json, String target, String beforeAfter, String child,
          PlatformContext platform) {
    MetadataStore s = withMutations(new WithMutationsCallback<MetadataStore>() {
      @Override
      public void doMutaion(MetadataStore collection) {
        Map<Object> md = fromCopyJsonWithMutation(json, platform);
        addWithMutation(collection, md, new String[] { target, beforeAfter, child }, platform);
        Scheduler.get().scheduleDeferred(new ScheduledCommand() {
          @Override
          public void execute() {
            Platform.get().current().selectItemInDesigner(md.get("itemId"), true);
          }
        });
      }
    });
    return s;
  }
}
