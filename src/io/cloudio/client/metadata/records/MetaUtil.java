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

package io.cloudio.client.metadata.records;

import java.util.HashMap;
import java.util.Map;

import io.cloudio.client.metadata.ComponentManager;
import jsinterop.annotations.JsIgnore;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class MetaUtil extends MetaConstants {

  private static final Map<String, Class> map = new HashMap<String, Class>();
  private static final Map<String, ComponentManager> mgrMap = new HashMap<String, ComponentManager>();

  private static final Map<String, Object> smap = new HashMap<>();

  private MetaUtil() {
  }

  public Object getComponent(String itemType) {
    return smap.get(itemType);
  }

  @JsIgnore
  public Class getIOComponent(String itemType) {
    return map.get(itemType);
  }

  public boolean isActionData(String itemType) {
    switch (itemType) {
    case ActionAbort:
    case ActionCheckCondition:
    case ActionClearDataSource:
    case ActionClearFilter:
    case ActionClearSort:
    case ActionCollapsed:
    case ActionConfirm:
    case ActionCopy:
    case ActionCreateMetadata:
    case ActionDelete:
    case ActionDuplicate:
    case ActionExportData:
    case ActionExportExcelSheets:
    case ActionForEachRow:
    case ActionForEachRowChange:
    case ActionForEachSelectedRow:
    case ActionGetGridColumnsTotal:
    case ActionGoToRecord:
    case ActionHide:
    case ActionHideShowColumn:
    case ActionInsert:
    case ActionInvokeDatasource:
    case ActionInvokeExternalService:
    case ActionInvokePopup:
    case ActionInvokeRESTService:
    case ActionJQueryCall:
    case ActionLink:
    case ActionLoop:
    case ActionLoopContinue:
    case ActionPause:
    case ActionPublishMessage:
    case ActionQuery:
    case ActionQueryGroup:
    case ActionQuerySql:
    case ActionRefresh:
    case ActionRefreshCombo:
    case ActionRemoveMetadata:
    case ActionRunExpression:
    case ActionSelectUnselectAllRecords:
    case ActionSelectUnselectCurrentRecord:
    case ActionSelectUnselectDirtyRecords:
    case ActionSetColumnHeader:
    case ActionSetDeleteAllowed:
    case ActionSetEnabled:
    case ActionSetFormat:
    case ActionSetGroupColumnHeading:
    case ActionSetHeading:
    case ActionSetHeight:
    case ActionSetInsertAllowed:
    case ActionSetRecordStatus:
    case ActionSetRequired:
    case ActionSetUpdateAllowed:
    case ActionSetWidth:
    case ActionSetWindowTitle:
    case ActionShow:
    case ActionShowHelp:
    case ActionShowInfo:
    case ActionUserChange:
    case ActionValidateLOV:
    case ActionViewDebugLog:
    case ActionXlsChartExport:
    case ButtonAction:
    case ExportCustomExcelTemplate:
    case GoToTarget:
    case ImportCustomExcelTemplate:
    case InvokeAction:
    case LOVCreateAndSelectAction:
    case MessageBox:
    case Popup:
    case ReferenceItem:
    case SearchAction:
    case SearchOnHeaderAction:
    case SetCriteria:
    case SwitchAction:
    case SwitchCase:
      return true;
    }
    return false;
  }

  public boolean isBaseStoreMetaData(String itemType) {
    switch (itemType) {
    case Calendar:
      return true;
    }
    return false;
  }

  public boolean isButtonDataIface(String itemType) {
    switch (itemType) {
    case Button:
    case ButtonGroup:
      return true;
    }
    return false;
  }

  public boolean isFieldTrigger(String itemType) {
    switch (itemType) {
    case TriggerOnBlur:
    case TriggerOnChange:
    case TriggerOnCheck:
    case TriggerOnClick:
    case TriggerOnDataChange:
    case TriggerOnFocus:
    case TriggerOnMouseOut:
    case TriggerOnMouseOver:
    case TriggerOnSelection:
    case TriggerOnSummaryClick:
    case TriggerOnUncheck:
    case TriggerOnUserChange:
      return true;
    }
    return false;
  }

  public boolean isFormChild(String itemType) {
    switch (itemType) {
    case TextField:
    case "TextField1":
    case NumberField:
    case MultiField:
      return true;
    }
    return false;
  }

  public boolean isHasAxisLabels(String itemType) {
    switch (itemType) {
    case Area2D:
    case Bar3D:
    case CombinationChart:
    case LineChart:
    case MarimekkoChart:
      return true;
    }
    return false;
  }

  public boolean isHasDataSource(String itemType) {
    switch (itemType) {
    case ActionDelete:
    case ActionDuplicateChild:
    case ActionGoToRecord:
    case ActionInsert:
    case ActionInvokeDatasource:
    case ActionInvokeExternalService:
    case ActionQuery:
    case ExportCustomExcelTemplate:
    case ImportCustomExcelTemplate:
      return true;
    }
    return false;
  }

  public boolean isHasFormat(String itemType) {
    switch (itemType) {
    case ColumnConfig:
    case DateColumnConfig:
    case Link:
    case NumberColumnConfig:
    case TextField:
      return true;
    }
    return false;
  }

  public boolean isHasHeight(String itemType) {
    switch (itemType) {
    case FieldSet:
    case Image:
    case ProgressBar:
    case SignaturePad:
    case TableLayoutContainer:
    case TextArea:
      return true;
    }
    return false;
  }

  public boolean isHasHotKey(String itemType) {
    switch (itemType) {
    case Menu:
    case TabItem:
      return true;
    }
    return false;
  }

  public boolean isHasInlinePreviewSupport(String itemType) {
    switch (itemType) {
    case Color:
    case TrendLine:
      return true;
    }
    return false;
  }

  public boolean isHasQueryAllowed(String itemType) {
    switch (itemType) {
    case ColumnConfig:
      return true;
    }
    return false;
  }

  public boolean isHasSearchPanel(String itemType) {
    switch (itemType) {
    case Grid:
    case PivotGrid:
      return true;
    }
    return false;
  }

  public boolean isHasShowOnHeader(String itemType) {
    switch (itemType) {
    case Button:
    case ButtonGroup:
    case Image:
    case Link:
    case Menu:
      return true;
    }
    return false;
  }

  public boolean isHasTargetItemId(String itemType) {
    switch (itemType) {
    case ActionDelete:
    case ActionExportData:
    case ActionGetGridColumnsTotal:
    case ActionInsert:
    case ActionQuery:
    case ActionQuerySql:
    case ButtonAction:
    case ExportCustomExcelTemplate:
    case ImportCustomExcelTemplate:
      return true;
    }
    return false;
  }

  public boolean isHasTextAlignment(String itemType) {
    switch (itemType) {
    case ColumnConfig:
    case DateColumnConfig:
    case Link:
    case NumberColumnConfig:
    case TextField:
      return true;
    }
    return false;
  }

  public boolean isHasTime(String itemType) {
    switch (itemType) {
    case DateTimeField:
    case SAPTimeField:
    case StringDateTimeField:
      return true;
    }
    return false;
  }

  public boolean isHasUiItemId(String itemType) {
    switch (itemType) {
    case ActionClearDataSource:
    case ActionClearFilter:
    case ActionClearSort:
    case ActionCollapsed:
    case ActionHide:
    case ActionInvokePopup:
    case ActionRefresh:
    case ActionRefreshCombo:
    case ActionSelectUnselectAllRecords:
    case ActionSelectUnselectCurrentRecord:
    case ActionSelectUnselectDirtyRecords:
    case ActionSetDeleteAllowed:
    case ActionSetEnabled:
    case ActionSetFormat:
    case ActionSetHeading:
    case ActionSetHeight:
    case ActionSetInsertAllowed:
    case ActionSetRecordStatus:
    case ActionSetRequired:
    case ActionSetUpdateAllowed:
    case ActionSetWidth:
    case ActionShow:
    case ActionShowHelp:
    case ActionUserChange:
    case ActionXlsChartExport:
    case InvokeAction:
      return true;
    }
    return false;
  }

  public boolean isHasViewAttribute(String itemType) {
    switch (itemType) {
    case GetData:
    case GetServiceData:
    case MatchRecord:
    case SetCriteria:
    case SetData:
    case SetServiceData:
      return true;
    }
    return false;
  }

  // public boolean isHasCategoryAttribute(String itemType) {
  // switch(itemType) {
  // return true;
  // }
  // return false;
  // }

  public boolean isHasVisibleCondition(String itemType) {
    switch (itemType) {
    case GridsterItem:
    case Portlet:
    case TabItem:
      return true;
    }
    return false;
  }

  public boolean isHasWidth(String itemType) {
    switch (itemType) {
    case Button:
    case ButtonGroup:
    case Menu:
    case TableLayoutContainer:
      return true;
    }
    return false;
  }

  public boolean isHasZaxisValueAttribute(String itemType) {
    switch (itemType) {
    case BubbleChart:
      return true;
    }
    return false;
  }

  public boolean isIsPivotGridChild(String itemType) {
    switch (itemType) {
    case AvailableConfigs:
    case DefaultAggregateConfigs:
    case DefaultColumnConfigs:
    case DefaultRowConfigs:
      return true;
    }
    return false;
  }

  public boolean isIsSetOrGetData(String itemType) {
    switch (itemType) {
    case GetData:
    case GetServiceData:
    case SetData:
    case SetMessageData:
    case SetServiceData:
      return true;
    }
    return false;
  }

  public boolean isItemData(String itemType) {
    switch (itemType) {
    case ActionAbort:
    case ActionCheckCondition:
    case ActionClearDataSource:
    case ActionClearFilter:
    case ActionClearSort:
    case ActionCollapsed:
    case ActionConfirm:
    case ActionCopy:
    case ActionCreateMetadata:
    case ActionDelete:
    case ActionDuplicate:
    case ActionDuplicateChild:
    case ActionExportData:
    case ActionExportExcelSheets:
    case ActionForEachRow:
    case ActionForEachRowChange:
    case ActionForEachSelectedRow:
    case ActionGetGridColumnsTotal:
    case ActionGoToRecord:
    case ActionHide:
    case ActionHideShowColumn:
    case ActionInsert:
    case ActionInvokeDatasource:
    case ActionInvokeExternalService:
    case ActionInvokePopup:
    case ActionInvokeRESTService:
    case ActionJQueryCall:
    case ActionLink:
    case ActionLoop:
    case ActionLoopContinue:
    case ActionPause:
    case ActionPublishMessage:
    case ActionQuery:
    case ActionQueryGroup:
    case ActionQuerySql:
    case ActionRefresh:
    case ActionRefreshCombo:
    case ActionRemoveMetadata:
    case ActionRunExpression:
    case ActionSelectUnselectAllRecords:
    case ActionSelectUnselectCurrentRecord:
    case ActionSelectUnselectDirtyRecords:
    case ActionSetColumnHeader:
    case ActionSetDeleteAllowed:
    case ActionSetEnabled:
    case ActionSetFormat:
    case ActionSetGroupColumnHeading:
    case ActionSetHeading:
    case ActionSetHeight:
    case ActionSetInsertAllowed:
    case ActionSetRecordStatus:
    case ActionSetRequired:
    case ActionSetUpdateAllowed:
    case ActionSetWidth:
    case ActionSetWindowTitle:
    case ActionShow:
    case ActionShowHelp:
    case ActionShowInfo:
    case ActionUserChange:
    case ActionValidateLOV:
    case ActionViewDebugLog:
    case ActionXlsChartExport:
    case AngularGauge:
    case AngularJSHtml:
    case AngularJSHtmlView:
    case Area2D:
    case Attachment:
    case AvailableConfigs:
    case Bar3D:
    case BubbleChart:
    case BulbGauge:
    case BulletGraph:
    case Button:
    case ButtonAction:
    case ButtonGroup:
    case Calendar:
    case Case:
    case CellStyle:
    case CheckBox:
    case CheckBoxMenuItem:
    case ChosenComboBox:
    case Color:
    case ColorColumn:
    case ColumnConfig:
    case CombinationChart:
    case ComboBox:
    case ComboLOVField:
    case CommentBox:
    case ContentPanel:
    case CustomSearchPanel:
    case CylinderGauge:
    case DataColumn:
    case DateColumnConfig:
    case DateField:
    case DatePicker:
    case DateTimeField:
    case DefaultAggregateConfigs:
    case DefaultColumnConfigs:
    case DefaultRowConfigs:
    case Email:
    case ExportCustomExcelTemplate:
    case FieldSet:
    case FormPanel:
    case FunnelChart:
    case FusionWidget:
    case Gantt:
    case GetData:
    case GetServiceData:
    case GoToTarget:
    case GoogleDriveAttachment:
    case GoogleMap:
    case Grid:
    case Gridster:
    case GridsterItem:
    case HeaderCellStyle:
    case Html:
    case IFrame:
    case Image:
    case ImportCustomExcelTemplate:
    case InfoCard:
    case InputSlider:
    case InvokeAction:
    case JQueryField:
    case JQueryGrid:
    case LOVCreateAndSelectAction:
    case LOVCreateContainer:
    case LOVEditContainer:
    case LOVField:
    case LayoutContainer:
    case LineChart:
    case Link:
    case MarimekkoChart:
    case MatchRecord:
    case Menu:
    case MenuItem:
    case MessageBox:
    case MultiField:
    case MultiLevelPie:
    case MultiSelectLOVField:
    case NumberColumnConfig:
    case NumberField:
    case Page:
    case Phone:
    case Pie3D:
    case PivotGrid:
    case Point:
    case Popup:
    case Portal:
    case Portlet:
    case ProgressBar:
    case RadioGroup:
    case RadioGroupMenu:
    case RadioMenuItem:
    case ReferenceItem:
    case ReportMenuItem:
    case RichText:
    case SAPDateField:
    case SAPTimeField:
    case ScatterChart:
    case SearchAction:
    case SearchOnHeaderAction:
    case SearchPanel:
    case SeparatorMenuItem:
    case ServerFormulaColumnConfig:
    case SetCriteria:
    case SetData:
    case SetMessageData:
    case SetServiceData:
    case Sheet:
    case SignaturePad:
    case StringDateField:
    case StringDateTimeField:
    case SwitchAction:
    case SwitchCase:
    case SwitchColumnConfig:
    case TabItem:
    case TabPanel:
    case TableLayoutContainer:
    case Template:
    case Text:
    case TextArea:
    case TextField:
    case ThermometerGauge:
    case TipText:
    case TrendLine:
    case TriggerOnAccordianActive:
    case TriggerOnAggregateClick:
    case TriggerOnBeforeCommit:
    case TriggerOnBeforeGridPageLeave:
    case TriggerOnBeforePopupClose:
    case TriggerOnBeforeQuery:
    case TriggerOnBeforeRecordCreate:
    case TriggerOnBeforeSearch:
    case TriggerOnBlur:
    case TriggerOnChange:
    case TriggerOnCheck:
    case TriggerOnClick:
    case TriggerOnCommit:
    case TriggerOnDataChange:
    case TriggerOnFocus:
    case TriggerOnMessageReceived:
    case TriggerOnMouseOut:
    case TriggerOnMouseOver:
    case TriggerOnMultiChange:
    case TriggerOnPageActive:
    case TriggerOnPageInit:
    case TriggerOnRecordCreate:
    case TriggerOnRecordSelect:
    case TriggerOnRecordUnSelect:
    case TriggerOnRowClick:
    case TriggerOnSelection:
    case TriggerOnSummaryClick:
    case TriggerOnTabActive:
    case TriggerOnUncheck:
    case TriggerOnUserChange:
    case TriggerRecordActive:
      return true;
    }
    return false;
  }

  public boolean isLOVChild(String itemType) {
    switch (itemType) {
    case ColumnConfig:
    case DateColumnConfig:
    case LOVCreateContainer:
    case LOVEditContainer:
    case NumberColumnConfig:
    case TriggerOnBeforeQuery:
      return true;
    }
    return false;
  }

  public boolean isNavigable(String itemType) {
    switch (itemType) {
    case IOTextField:
    case IONumberField:
    case IODateField:
    case IOCheckbox:
    case IOSelect:
    case IOGridNumberColumn:
    case IOGridStringColumn:
    case IOGridDateColumn:
    case IOGridCheckboxColumn:
    case IOGridSelectColumn:

      return true;
    }
    return false;
  }

  public boolean isPanelData(String itemType) {
    switch (itemType) {
    case ActionDelete:
    case ActionDuplicate:
    case ActionDuplicateChild:
    case ActionExportExcelSheets:
    case ActionForEachRow:
    case ActionForEachRowChange:
    case ActionForEachSelectedRow:
    case ActionGoToRecord:
    case ActionInsert:
    case ActionInvokeDatasource:
    case ActionInvokeExternalService:
    case ActionInvokeRESTService:
    case ActionLoop:
    case ActionPublishMessage:
    case ActionQuery:
    case ActionQueryGroup:
    case Button:
    case ButtonGroup:
    case Calendar:
    case Case:
    case ColumnConfig:
    case DateColumnConfig:
    case ExportCustomExcelTemplate:
    case FusionWidget:
    case GoogleMap:
    case Menu:
    case MenuItem:
    case NumberColumnConfig:
    case RadioGroupMenu:
    case Sheet:
    case SwitchAction:
    case SwitchCase:
      return true;
    }
    return false;
  }

  public boolean isStoreMetaData(String itemType) {
    switch (itemType) {
    case LayoutContainer:
      return true;
    }
    return false;
  }

  public boolean isTableData(String itemType) {
    switch (itemType) {
    case AngularJSHtmlView:
    case Grid:
    case JQueryGrid:
    case PivotGrid:
      return true;
    }
    return false;
  }

  public boolean isTrigger(String itemType) {
    switch (itemType) {
    case TriggerOnAccordianActive:
    case TriggerOnAggregateClick:
    case TriggerOnBeforeCommit:
    case TriggerOnBeforeGridPageLeave:
    case TriggerOnBeforePopupClose:
    case TriggerOnBeforeQuery:
    case TriggerOnBeforeRecordCreate:
    case TriggerOnBeforeSearch:
    case TriggerOnCommit:
    case TriggerOnMessageReceived:
    case TriggerOnMultiChange:
    case TriggerOnPageActive:
    case TriggerOnPageInit:
    case TriggerOnRecordCreate:
    case TriggerOnRecordSelect:
    case TriggerOnRecordUnSelect:
    case TriggerOnRowClick:
    case TriggerOnTabActive:
    case TriggerRecordActive:
      return true;
    }
    return false;
  }

  @JsIgnore
  public void register(String itemType, Class clazz) {
    map.put(itemType, clazz);
  }

  public void register(String itemType, Object comp) {
    // if (map.containsKey(itemType) || smap.containsKey(itemType)) {
    // throw new RuntimeException("Component with type " + itemType + " already
    // registered!");
    // }
    smap.put(itemType, comp);
  }

  public void registerComponentManager(String itemType, ComponentManager comp) {
    // if (mgrMap.containsKey(itemType)) {
    // throw new RuntimeException("ComponentManager with type " + itemType + "
    // already registered!");
    // }
    mgrMap.put(itemType, comp);
  }

  public ComponentManager getComponentManager(String itemType) {
    return mgrMap.get(itemType);
  }

  static MetaUtil me;

  public static MetaUtil get() {
    if (me == null) {
      me = new MetaUtil();
    }
    return me;
  }

}
