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

import com.google.gwt.dom.client.NativeEvent;

import elemental2.core.JsObject;
import gwt.react.client.components.StatelessComponent;
import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.data.Record;
import io.cloudio.client.immutablejs.Map;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")

public class ComponentManager {

  public native StatelessComponent<BaseProps> getComponent(Platform platform);

  public native StatelessComponent<BaseProps> getDevComponent(Platform platform);

  public native Map<Object> genDefaultMetadata();

  public native boolean canBeAParentOf(String itemType);

  public native boolean canBeAChildOf(String itemType);

  public native JsObject updateProps(BaseProps props, Record record);

  public native boolean beforeDragStart(NativeEvent event);

  public native boolean beforeDrop(String parentItemType, NativeEvent event);

  public native Map<Object> afterDrop(Map<Object> itemData, Map<Object> parent);

  public native String validateProperty(String property, Object value, Map<Object> itemData);

  public native Map<Object> onPropertyChange(String property, Object value, Map<Object> itemData);

  public native boolean isPropertyVisible(String property, Object value, Map<Object> itemData);

  public native Property getDefinitionForProperty(String property);

}
