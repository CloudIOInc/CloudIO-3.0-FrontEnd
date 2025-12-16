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

import io.cloudio.client.metadata.ComponentManager;
import io.cloudio.client.metadata.Property;
import io.cloudio.client.metadata.UndoRedoHistory;
import io.cloudio.client.metadata.records.MetaUtil;
import jsinterop.annotations.JsType;

// Since we cannot access the jsoverlay methods on Store from js... StoreHelper is the workaround 

@JsType(namespace = "iogwt")
public class StoreHelper {
  private final UndoRedoHistory<MetadataStore> undoRedoHistory = new UndoRedoHistory<>(200);
  private MetadataStore store;
  private MetadataStore backup;
  private MetadataStore origStore;
  private String pageId;

  public String getPageId() {
    return pageId;
  }

  public void save() {
    this.undoRedoHistory.save();
    this.origStore = this.store;
  }

  public UndoRedoHistory<MetadataStore> getUndoRedoHistory() {
    return undoRedoHistory;
  }

  public void use(MetadataStore store) {
    this.store = store;
  }

  public StoreHelper(String pageId, MetadataStore store) {
    this.pageId = pageId;
    this.store = store;
    this.origStore = store;
  }

  public final boolean isParentChild(String parent, String child) {
    return MetadataStore.isParentChild(store, parent, child);
  }

  public final boolean isDirectChild(String parent, String child) {
    return MetadataStore.isDirectChild(store, parent, child);
  }

  public final Map<Object> item(String itemId) {
    return this.store.item(itemId);
  }

  public final boolean isItemDirty(String itemId) {
    if (this.origStore == this.store) {
      return false;
    }
    Map<Object> item = this.store.item(itemId);
    Map<Object> origItem = this.origStore.item(itemId);
    if (item == null || origItem == null) {
      return true;
    }
    // if (item.size != origItem.size) {
    // return true;
    // }
    if (!MetadataStore.isSamePath(this.origStore.itemPath(itemId), this.store.itemPath(itemId))) {
      return true;
    }
    Object obj = item.find((value, key) -> {
      if (!"children".equals(key) && key.charAt(0) != '$' && value != origItem.get(key)) {
        return true;
      }
      return false;
    });
    return obj != null;
  }

  public final String getItemChanges(String itemId) {
    if (this.origStore == this.store) {
      return "";
    }
    Map<Object> md = this.store.item(itemId);
    Map<Object> origMd = this.origStore.item(itemId);
    if (md == null || origMd == null) {
      return origMd != null ? "Deleted" : "Added";
    }
    ComponentManager compMgr = MetaUtil.get().getComponentManager(md.get("itemType"));
    StringBuilder sb = new StringBuilder();
    md.forEach((value, key) -> {
      if (!"children".equals(key) && !"$transient".equals(key) && value != origMd.get(key)) {
        Object origValue = origMd.get(key);
        if (sb.length() > 0) {
          sb.append(", ");
        }
        Property property = compMgr.getDefinitionForProperty(key);
        String dataType;
        if (property == null) {
          sb.append(key);
          dataType = "Text";
        } else {
          sb.append(property.getLabel());
          dataType = property.getDataType();
        }
        switch (dataType) {
        case "YN": {
          sb.append(" is <mark>");
          sb.append("Y".equals(value) ? "Checked" : "Unchecked");
          sb.append("</mark>");
          break;
        }
        default: {
          if (origValue == null || "".equals(origValue)) {
            sb.append(" set to <mark>").append(value).append("</mark>");
          } else if (value == null || "".equals(value)) {
            sb.append(" is <span class=\"text-danger\">removed</span>");
          } else {
            sb.append(" changed from <mark>").append(origValue).append("</mark> to <mark>").append(value)
                    .append("</mark>");
          }
        }
        }
      }
      return true;
    });

    if (!MetadataStore.isSamePath(this.origStore.itemPath(itemId), this.store.itemPath(itemId))) {
      sb.append("<p><mark>Position Changed</mark></p>");
    }

    return sb.toString();
  }

  public final String getParentItemId(String childItemId) {
    return MetadataStore.getParentItemId(this.store, childItemId);
  }

  public final Map<Object> findParentOfType(String childItemId, String parentType) {
    return MetadataStore.findParentOfType(this.store, childItemId, parentType);
  }

  public final String getPreviousItemId(String itemId) {
    return MetadataStore.getPreviousItemId(this.store, itemId);
  }

  public final String getNextItemId(String itemId) {
    return MetadataStore.getNextItemId(this.store, itemId, false);
  }

  public final Map<Object> getParentItemData(String childItemId) {
    String parentItemId = getParentItemId(childItemId);
    return parentItemId == null ? null : item(parentItemId);
  }

  public final Map<Object> rootMetaData() {
    return (Map<Object>) this.store.get("root");
  }

  public final Map<Object> pageData() {
    return rootMetaData();
  }

  public MetadataStore getStore() {
    return this.store;
  }

  public void backup() {
    this.backup = this.store;
  }

  public void restore() {
    if (this.backup != null) {
      this.store = this.backup;
      // this.backup = null;
    }
  }

  public void clearBackup() {
    this.backup = null;
  }
}
