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

package io.cloudio.client.components;

import static io.cloudio.client.metadata.records.MetaProps.fieldLabel;
import static io.cloudio.client.metadata.records.MetaProps.isValidateOnCommit;
import static io.cloudio.client.metadata.records.MetaProps.itemId;
import static io.cloudio.client.metadata.records.MetaProps.itemType;
import static io.cloudio.client.metadata.records.MetaProps.viewAttribute;

import elemental2.core.JsObject;
import gwt.react.client.api.React;
import gwt.react.client.elements.ReactElement;
import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.Console;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.Record;
import io.cloudio.client.data.ValidationFieldInfo;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.metadata.ComponentManager;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.UpdatePropFunction;
import io.cloudio.client.metadata.records.MetaUtil;

public class ComponentRenderer {

  public static ReactElement<?, ?> render(Map<Object> md, BaseProps p, UpdatePropFunction updatePropFunction) {
    return render(md, null, p, updatePropFunction);
  }

  public static ReactElement<?, ?> render(Map<Object> md, Record record, BaseProps p,
          UpdatePropFunction updatePropFunction) {
    BaseProps props = BaseProps.make(md, record, p);
    if (md != null) {
      props.key = props.platform.isDeveloperMode() ? itemId(md) + "-dev" : itemId(md);
    }
    return render(props, updatePropFunction);
  }

  public static ReactElement<?, ?> render(BaseProps props, UpdatePropFunction updatePropFunction) {

    ReactElement<?, ?> comp = null;
    if (updatePropFunction != null) {
      props = updatePropFunction.execute(props);
    }
    if (props.iokey != null) {
      props.key = props.iokey;
    }
    // delete the iokey so it won't be passed down to the children causing
    // duplicate key issue
    props.iokey = null;
    if (props.md != null) {
      String itemType = itemType(props.md);

      if (props.platform instanceof PlatformContext && props.record != null && props.record.store != null
              && isValidateOnCommit(props.md)) {
        String viewAttribute = viewAttribute(props.md);
        if (viewAttribute != null) {
          ValidationFieldInfo fieldInfo = createValidationFieldInfo(props);
          props.record.store.addValidationField(viewAttribute, fieldInfo);
        }
      }

      Class clazz = MetaUtil.get().getIOComponent(itemType);

      ComponentManager compMgr = MetaUtil.get().getComponentManager(itemType);
      if (compMgr != null) {
        JsObject valueProps = compMgr.updateProps(props, props.record);
        if (valueProps != null) {
          // props.remove("record");
          props = props.merge(valueProps);
        }
      }

      if (clazz != null) {
        comp = React.createElement(clazz, props);
      } else {
        Object c = null;
        if (props.platform.isDeveloperMode() && props.pageLevel == IOReactAPI.getIO().getTotalAbstracts()
                && !props.dyna) {
          c = MetaUtil.get().getComponent(itemType + ".dev");
          if (c == null) {
            Console.log("Missing " + itemType + ".dev!!!");
          } else {
            // Console.log("Loading " + itemType + ".dev");
          }
        }
        if (c == null) {
          // not dev mode or there is not different dev component
          // Console.log("Loading " + itemType);
          c = MetaUtil.get().getComponent(itemType);
        }
        if (c != null) {
          c = IOReactAPI.getIO().pulseWrapper(c, props);
          c = IOReactAPI.getIO().hoverWrapper(c, props);
          c = IOReactAPI.getIO().hocWrapper(c, props);

          // responsible to add dataStore listeners and set records & record
          // props to the given component
          c = IOReactAPI.getIO().wrapDataSource(c, props);
          c = IOReactAPI.getIO().preRenderWrapper(c, props);

          // ioComponentWrapper should be the top most HOC
          c = IOReactAPI.getIO().ioComponentWrapper(c, props);
          comp = React.createElement(c, props);
        } else {
          Console.error("Missing component of type " + itemType);
          props.md = props.md.set("color", "red").set("icon", "fal fa-exclamation-circle")
                  .set("toolTip", "Missing component of type " + itemType).set("itemId", itemId(props.md));
          return React.createElement(
                  MetaUtil.get().getComponent(props.platform.isDeveloperMode() ? "io.Icon.dev" : "io.Icon"), props);
        }
      }
    }
    return comp;
  }

  private static ValidationFieldInfo createValidationFieldInfo(BaseProps props) {
    ValidationFieldInfo fieldInfo = new ValidationFieldInfo();
    fieldInfo.setFieldLabel(fieldLabel(props.md));
    fieldInfo.setItemId(itemId(props.md));
    fieldInfo.setPageState(props.platform.getPageState());
    fieldInfo.setParams(IOReactAPI.getIO().getStateService().getParams());
    return fieldInfo;
  }

}
