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

import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.Record;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;

public class MetaProps {
  public static final String LayoutDataUnCheckAllCondition(Map<?> md) {
    return (String) md.get("LayoutDataUnCheckAllCondition");
  }

  public static final String action(Map<?> md) {
    return (String) md.get("action");
  }

  public static final Boolean active(Map<?> md) {
    return (Boolean) "Y".equals(md.get("active"));
  }

  public static final Double activeTab(Map<?> md) {
    return (Double) md.get("activeTab");
  }

  public static final String actualItemId(Map<?> md) {
    return (String) md.get("actualItemId");
  }

  public static final String actualPageUid(Map<?> md) {
    return (String) md.get("actualPageUid");
  }

  public static final String aggregateColumnColors(Map<?> md) {
    return (String) md.get("aggregateColumnColors");
  }

  public static final String alignment(Map<?> md) {
    return (String) md.get("alignment");
  }

  public static final Boolean allowBlank(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowBlank"));
  }

  public static final Boolean allowDecimals(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowDecimals"));
  }

  public static final Boolean allowExport(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowExport"));
  }

  public static final Boolean allowImport(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowImport"));
  }

  public static final Boolean allowInvalidValue(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowInvalidValue"));
  }

  public static final Boolean allowMultiColumnSort(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowMultiColumnSort"));
  }

  public static final Boolean allowMultiSelection(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowMultiSelection"));
  }

  public static final Boolean allowNegative(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowNegative"));
  }

  public static final Boolean allowRecordCreationOnFilter(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowRecordCreationOnFilter"));
  }

  public static final Boolean allowRightClick(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowRightClick"));
  }

  public static final Boolean allowUserPersonalization(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowUserPersonalization"));
  }

  public static final Boolean allowWildCardValue(Map<?> md) {
    return (Boolean) "Y".equals(md.get("allowWildCardValue"));
  }

  public static final Double alpha(Map<?> md) {
    return (Double) md.get("alpha");
  }

  public static final String altText(Map<?> md) {
    return (String) md.get("altText");
  }

  public static final String alternateHGridColor(Map<?> md) {
    return (String) md.get("alternateHGridColor");
  }

  public static final Boolean animCollapse(Map<?> md) {
    return (Boolean) "Y".equals(md.get("animCollapse"));
  }

  public static final Boolean animScroll(Map<?> md) {
    return (Boolean) "Y".equals(md.get("animScroll"));
  }

  public static final Boolean animation(Map<?> md) {
    return (Boolean) "Y".equals(md.get("animation"));
  }

  public static final String applicableEndDate(Map<?> md) {
    return (String) md.get("applicableEndDate");
  }

  public static final String applicableStartDate(Map<?> md) {
    return (String) md.get("applicableStartDate");
  }

  public static final Boolean areaOverColumn(Map<?> md) {
    return (Boolean) "Y".equals(md.get("areaOverColumn"));
  }

  public static final Boolean asynchronous(Map<?> md) {
    return (Boolean) "Y".equals(md.get("asynchronous"));
  }

  public static final String attachmentAttribute(Map<?> md) {
    return (String) md.get("attachmentAttribute");
  }

  /*
   * public static final Map<String> attrItemMap(Map<?> md) { return
   * (Map<String>) md.get("attrItemMap"); }
   */
  public static final String attributeName(Map<?> md) {
    return (String) md.get("attributeName");
  }

  public static final String attributeValue(Map<?> md) {
    return (String) md.get("attributeValue");
  }

  public static final Boolean auditAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("auditAllowed"));
  }

  public static final Boolean autoExpand(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoExpand"));
  }

  public static final Boolean autoExpandFirstNode(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoExpandFirstNode"));
  }

  public static final Boolean autoFill(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoFill"));
  }

  public static final Boolean autoFocus(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoFocus"));
  }

  public static final Boolean autoHeight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoHeight"));
  }

  public static final Boolean autoHide(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoHide"));
  }

  public static final Boolean autoHighlightFirstRow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoHighlightFirstRow"));
  }

  public static final Boolean autoQuery(Map<?> md) {
    return "Y".equals(md.get("autoQuery"));
  }

  public static final int autoRefreshInterval(Map<?> md) {
    if (!md.has("autoRefreshInterval") || md.get("autoRefreshInterval") == null) {
      return 0;
    }
    Number d = (Number) md.get("autoRefreshInterval");
    return d.intValue();
  }

  public static final Boolean autoSelect(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoSelect"));
  }

  public static final Boolean autoSelectFirstChild(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoSelectFirstChild"));
  }

  public static final Boolean autoSelectFirstRow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoSelectFirstRow"));
  }

  public static final Boolean autoTab(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoTab"));
  }

  public static final Boolean autoTaskBarHeight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autoTaskBarHeight"));
  }

  public static final Boolean autonomous(Map<?> md) {
    return (Boolean) "Y".equals(md.get("autonomous"));
  }

  public static final String bgColor(Map<?> md) {
    return (String) md.get("bgColor");
  }

  public static final String bgImageDisplayMode(Map<?> md) {
    return (String) md.get("bgImageDisplayMode");
  }

  public static final String bgImageUrl(Map<?> md) {
    return (String) md.get("bgImageUrl");
  }

  public static final String bindDSFullName(Map<?> md) {
    return (String) md.get("bindDSFullName");
  }

  public static final Boolean bindOnKeyUp(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bindOnKeyUp"));
  }

  public static final String bodyAttribute(Map<?> md) {
    return (String) md.get("bodyAttribute");
  }

  public static final Boolean bodyBorder(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bodyBorder"));
  }

  public static final Boolean bold(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bold"));
  }

  public static final Boolean border(Map<?> md) {
    return (Boolean) "Y".equals(md.get("border"));
  }

  public static final Double borderAlpha(Map<?> md) {
    return (Double) md.get("borderAlpha");
  }

  public static final String borderBottomColor(Map<?> md) {
    return (String) md.get("borderBottomColor");
  }

  public static final String borderColor(Map<?> md) {
    return (String) md.get("borderColor");
  }

  public static final String borderLeftColor(Map<?> md) {
    return (String) md.get("borderLeftColor");
  }

  public static final String borderRightColor(Map<?> md) {
    return (String) md.get("borderRightColor");
  }

  public static final String borderTopColor(Map<?> md) {
    return (String) md.get("borderTopColor");
  }

  public static final String bottomText(Map<?> md) {
    return (String) md.get("bottomText");
  }

  public static final Boolean bufferView(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bufferView"));
  }

  public static final Boolean bufferViewColumns(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bufferViewColumns"));
  }

  public static final Boolean bulkExport(Map<?> md) {
    return (Boolean) "Y".equals(md.get("bulkExport"));
  }

  public static final String buttonAlign(Map<?> md) {
    return (String) md.get("buttonAlign");
  }

  public static final Boolean cacheChildrenRecords(Map<?> md) {
    return (Boolean) "Y".equals(md.get("cacheChildrenRecords"));
  }

  public static final Boolean cacheQuery(Map<?> md) {
    return (Boolean) "Y".equals(md.get("cacheQuery"));
  }

  public static final Double calendarHeight(Map<?> md) {
    return (Double) md.get("calendarHeight");
  }

  public static final String canvasBgColor(Map<?> md) {
    return (String) md.get("canvasBgColor");
  }

  public static final String categoryAttribute(Map<?> md) {
    return (String) md.get("categoryAttribute");
  }

  public static final String categoryBgColor(Map<?> md) {
    return (String) md.get("categoryBgColor");
  }

  public static final Boolean categoryBold(Map<?> md) {
    return (Boolean) "Y".equals(md.get("categoryBold"));
  }

  public static final String categoryFontColor(Map<?> md) {
    return (String) md.get("categoryFontColor");
  }

  public static final String categoryFontSize(Map<?> md) {
    return (String) md.get("categoryFontSize");
  }

  public static final String categoryHeaderDateFormat(Map<?> md) {
    return (String) md.get("categoryHeaderDateFormat");
  }

  public static final String categoryKeyAttribute(Map<?> md) {
    return (String) md.get("categoryKeyAttribute");
  }

  public static final String centerLabel(Map<?> md) {
    return (String) md.get("centerLabel");
  }

  public static final String checkboxName(Map<?> md) {
    return (String) md.get("checkboxName");
  }

  public static final Boolean checkboxToggle(Map<?> md) {
    return (Boolean) "Y".equals(md.get("checkboxToggle"));
  }

  public static final String checkedValue(Map<?> md) {
    return (String) md.get("checkedValue");
  }

  public static final Boolean clearBeforeInsert(Map<?> md) {
    return (Boolean) "Y".equals(md.get("clearBeforeInsert"));
  }

  public static final Boolean clearResultsOnPageActive(Map<?> md) {
    return (Boolean) "Y".equals(md.get("clearResultsOnPageActive"));
  }

  public static final Boolean closable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("closable"));
  }

  public static final String code(Map<?> md) {
    return (String) md.get("code");
  }

  /*
   * public static final int col(Map<?> md) { return (int) md.get("col"); }
   */
  public static final String collapsed(Map<?> md) {
    return (String) md.get("collapsed");
  }

  public static final Boolean collapsible(Map<?> md) {
    return (Boolean) "Y".equals(md.get("collapsible"));
  }

  public static final String color(Map<?> md) {
    return (String) md.get("color");
  }

  public static final String colorAttribute(Map<?> md) {
    return (String) md.get("colorAttribute");
  }

  public static final String colorKeyAttribute(Map<?> md) {
    return (String) md.get("colorKeyAttribute");
  }

  public static final String cols(Map<?> md) {
    return (String) md.get("cols");
  }

  /*
   * public static final List<UserColumnConfigsData> columnConfigs(Map<?> md) {
   * return (List<UserColumnConfigsData>) md.get("columnConfigs"); }
   */
  public static final String columnItemId(Map<?> md) {
    return (String) md.get("columnItemId");
  }

  public static final Double columns(Map<?> md) {
    return (Double) md.get("columns");
  }

  public static final String columnsItemId(Map<?> md) {
    return (String) md.get("columnsItemId");
  }

  public static final String comboDataSource(Map<?> md) {
    return (String) md.get("comboDataSource");
  }

  public static final String comboDisplayAttribute(Map<?> md) {
    return (String) md.get("comboDisplayAttribute");
  }

  public static final String comboLovDataSource(Map<?> md) {
    return (String) md.get("comboLovDataSource");
  }

  public static final String comboLovMaping(Map<?> md) {
    return (String) md.get("comboLovMaping");
  }

  public static final String comboLovOrderByClause(Map<?> md) {
    return (String) md.get("comboLovOrderByClause");
  }

  public static final String comboLovWhereClause(Map<?> md) {
    return (String) md.get("comboLovWhereClause");
  }

  public static final Double comboMaxListHeight(Map<?> md) {
    return (Double) md.get("comboMaxListHeight");
  }

  public static final Double comboMinListWidth(Map<?> md) {
    return (Double) md.get("comboMinListWidth");
  }

  public static final Double comboQueryDelay(Map<?> md) {
    return (Double) md.get("comboQueryDelay");
  }

  public static final String comboValueAttribute(Map<?> md) {
    return (String) md.get("comboValueAttribute");
  }

  public static final String comments(Map<?> md) {
    return (String) md.get("comments");
  }

  /*
   * public static final Integer commentsCount(Map<?> md) { return (Integer)
   * md.get("commentsCount"); }
   */
  public static final Boolean commitOnActive(Map<?> md) {
    return (Boolean) "Y".equals(md.get("commitOnActive"));
  }

  public static final Boolean commitOnChange(Map<?> md) {
    return (Boolean) "Y".equals(md.get("commitOnChange"));
  }

  public static final Boolean commitOnUpload(Map<?> md) {
    return (Boolean) "Y".equals(md.get("commitOnUpload"));
  }

  public static final String condition(Map<?> md) {
    return (String) md.get("condition");
  }

  public static final String confirmMessage(Map<?> md) {
    return (String) md.get("confirmMessage");
  }

  public static final Boolean connectorDashed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("connectorDashed"));
  }

  public static final String consoleItemId(Map<?> md) {
    return (String) md.get("consoleItemId");
  }

  public static final Boolean contextHelpExists(Map<?> md) {
    return (Boolean) "Y".equals(md.get("contextHelpExists"));
  }

  public static final Boolean controlItem(Map<?> md) {
    return (Boolean) "Y".equals(md.get("controlItem"));
  }

  public static final String createButtonText(Map<?> md) {
    return (String) md.get("createButtonText");
  }

  public static final Boolean created(Map<?> md) {
    return (Boolean) "Y".equals(md.get("created"));
  }

  public static final Double createdBy(Map<?> md) {
    return (Double) md.get("createdBy");
  }

  /*
   * public static final Timestamp creationDate(Map<?> md) { return (Timestamp)
   * md.get("creationDate"); }
   */
  public static final String currencyCode(Map<?> md) {
    return (String) md.get("currencyCode");
  }

  public static final Boolean customPivotConfig(Map<?> md) {
    return (Boolean) "Y".equals(md.get("customPivotConfig"));
  }

  public static final Boolean cyclicReferenced(Map<?> md) {
    return (Boolean) "Y".equals(md.get("cyclicReferenced"));
  }

  public static final String cylFillColor(Map<?> md) {
    return (String) md.get("cylFillColor");
  }

  public static final Double cylRadius(Map<?> md) {
    return (Double) md.get("cylRadius");
  }

  public static final Double dashGap(Map<?> md) {
    return (Double) md.get("dashGap");
  }

  public static final Double dashLen(Map<?> md) {
    return (Double) md.get("dashLen");
  }

  public static final Double dashLength(Map<?> md) {
    return (Double) md.get("dashLength");
  }

  public static final Boolean dashed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("dashed"));
  }

  public static final String dataSource(Map<?> md, String pageState) {
    // if useExistingDataSource is set, then it's as good as having a dataSource
    // at this md level
    // if you want to check if the prop is actually set then use
    // md.get("dataSource") instead
    if (useExistingDataSource(md) || "io.QuickFilter".equals(itemType(md))) {
      String dataSourceAlias = dataSourceAlias(md);
      if (dataSourceAlias != null) {
        AbstractDataStore store = AbstractDataStore.getDataStoreFromCache(dataSourceAlias, null, pageState);
        if (store != null) {
          return store.dataSource;
        }
      }
      return null;
    }
    return (String) md.get("dataSource");
  }

  public static final Boolean useExistingDataSource(Map<?> md) {
    return "Y".equals(md.get("useExistingDataSource"));
  }

  public static final Boolean hasDataSource(Map<?> md) {
    return md.get("dataSource") != null || md.get("comboDataSource") != null || md.get("lovDataSource") != null;
  }

  public static final String dataSourceAlias(Map<?> md) {
    return (String) md.get("dataSourceAlias");
  }

  public static final String print(Map<?> md) {
    return md.get("itemId") + " [" + md.get("itemType") + "]";
  }

  public static final String dateFormat(Map<?> md) {
    return (String) md.get("dateFormat");
  }

  public static final String datetimeAttribute(Map<?> md) {
    return (String) md.get("datetimeAttribute");
  }

  public static final Boolean defaultChecked(Map<?> md) {
    return (Boolean) "Y".equals(md.get("defaultChecked"));
  }

  public static final Double defaultColumnExpandLevel(Map<?> md) {
    return (Double) md.get("defaultColumnExpandLevel");
  }

  public static final String defaultHeaderCollapseExpression(Map<?> md) {
    return (String) md.get("defaultHeaderCollapseExpression");
  }

  public static final Double defaultRowExpandLevel(Map<?> md) {
    return (Double) md.get("defaultRowExpandLevel");
  }

  public static final String defaultSearchView(Map<?> md) {
    return (String) md.get("defaultSearchView");
  }

  public static final String defaultSelectionCondition(Map<?> md) {
    return (String) md.get("defaultSelectionCondition");
  }

  public static final String defaultValue(Map<?> md) {
    return (String) md.get("defaultValue");
  }

  public static final String defaultWhereClause(Map<?> md) {
    return (String) md.get("defaultWhereClause");
  }

  public static final Double defaultRowCount(Map<?> md) {
    return (Double) md.get("defaultRowCount");
  }

  public static final Double deferLevel(Map<?> md) {
    return (Double) md.get("deferLevel");
  }

  public static final Boolean deleteAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("deleteAllowed"));
  }

  public static final String delimeter(Map<?> md) {
    return (String) md.get("delimeter");
  }

  public static final Boolean demoContext(Map<?> md) {
    return (Boolean) "Y".equals(md.get("demoContext"));
  }

  public static final String dependentScripts(Map<?> md) {
    return (String) md.get("dependentScripts");
  }

  public static final String disableCondition(Map<?> md) {
    return (String) md.get("disableCondition");
  }

  public static final Boolean disableCopyPaste(Map<?> md) {
    return (Boolean) "Y".equals(md.get("disableCopyPaste"));
  }

  public static final Boolean disableDrillDown(Map<?> md) {
    return (Boolean) "Y".equals(md.get("disableDrillDown"));
  }

  public static final Boolean disableTabSelection(Map<?> md) {
    return (Boolean) "Y".equals(md.get("disableTabSelection"));
  }

  public static final String disabledDates(Map<?> md) {
    return (String) md.get("disabledDates");
  }

  public static final String displayAttribute(Map<?> md) {
    return (String) md.get("displayAttribute");
  }

  public static final String displayLinkCondition(Map<?> md) {
    return (String) md.get("displayLinkCondition");
  }

  public static final String displayValue(Map<?> md) {
    return (String) md.get("displayValue");
  }

  public static final String displayViewAttribute(Map<?> md) {
    return (String) md.get("displayViewAttribute");
  }

  public static final Boolean dualYAxisChart(Map<?> md) {
    return (Boolean) "Y".equals(md.get("dualYAxisChart"));
  }

  public static final String editButtonText(Map<?> md) {
    return (String) md.get("editButtonText");
  }

  public static final Boolean editable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("editable"));
  }

  public static final String emptyChartText(Map<?> md) {
    return (String) md.get("emptyChartText");
  }

  public static final String emptyText(Map<?> md) {
    return (String) md.get("emptyText");
  }

  public static final String emptyValueText(Map<?> md) {
    return (String) md.get("emptyValueText");
  }

  public static final Boolean enableColumnFreeze(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableColumnFreeze"));
  }

  public static final Boolean enableDoubleClickForEdit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableDoubleClickForEdit"));
  }

  public static final Boolean enableDrillDown(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableDrillDown"));
  }

  public static final Boolean enableHeaderDrillDown(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableHeaderDrillDown"));
  }

  public static final Boolean enableHeaderFilters(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableHeaderFilters"));
  }

  public static final Boolean enableRenderingLogs(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableRenderingLogs"));
  }

  public static final Boolean enableRowDrillDown(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableRowDrillDown"));
  }

  public static final Boolean enableSavedSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableSavedSearch"));
  }

  public static final Boolean enableSpreadsheetCopy(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enableSpreadsheetCopy"));
  }

  public static final Boolean enabled(Map<?> md) {
    return (Boolean) "Y".equals(md.get("enabled"));
  }

  public static final String endDateAttribute(Map<?> md) {
    return (String) md.get("endDateAttribute");
  }

  public static final String endTimeAttribute(Map<?> md) {
    return (String) md.get("endTimeAttribute");
  }

  public static final Double endValue(Map<?> md) {
    return (Double) md.get("endValue");
  }

  public static final String endValueCondition(Map<?> md) {
    return (String) md.get("endValueCondition");
  }

  public static final String eventIdAttribute(Map<?> md) {
    return (String) md.get("eventIdAttribute");
  }

  public static final Boolean exactMatch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("exactMatch"));
  }

  public static final Boolean excludeSearchFromUserPerz(Map<?> md) {
    return (Boolean) "Y".equals(md.get("excludeSearchFromUserPerz"));
  }

  public static final Boolean executeChildQueries(Map<?> md) {
    return (Boolean) "Y".equals(md.get("executeChildQueries"));
  }

  public static final String exitCondition(Map<?> md) {
    return (String) md.get("exitCondition");
  }

  public static final Boolean expandAllGroups(Map<?> md) {
    return (Boolean) "Y".equals(md.get("expandAllGroups"));
  }

  public static final Boolean expandGroups(Map<?> md) {
    return (Boolean) "Y".equals(md.get("expandGroups"));
  }

  public static final String exportSheetGroupAttribute(Map<?> md) {
    return (String) md.get("exportSheetGroupAttribute");
  }

  public static final String expression(Map<?> md) {
    return (String) md.get("expression");
  }

  public static final String externalServiceClassName(Map<?> md) {
    return (String) md.get("externalServiceClassName");
  }

  public static final String failureMessage(Map<?> md) {
    return (String) md.get("failureMessage");
  }

  public static final String fieldLabel(Map<?> md) {
    return (String) md.get("fieldLabel");
  }

  public static final Double fieldWidth(Map<?> md) {
    return (Double) md.get("fieldWidth");
  }

  public static final String fileName(Map<?> md) {
    return (String) md.get("fileName");
  }

  public static final String fileType(Map<?> md) {
    return (String) md.get("fileType");
  }

  public static final String fillForegroundColor(Map<?> md) {
    return (String) md.get("fillForegroundColor");
  }

  public static final String fillPattern(Map<?> md) {
    return (String) md.get("fillPattern");
  }

  public static final Boolean filterBeforeDisplay(Map<?> md) {
    return (Boolean) "Y".equals(md.get("filterBeforeDisplay"));
  }

  public static final String filterDataType(Map<?> md) {
    return (String) md.get("filterDataType");
  }

  public static final Boolean fontBold(Map<?> md) {
    return (Boolean) "Y".equals(md.get("fontBold"));
  }

  public static final String fontColor(Map<?> md) {
    return (String) md.get("fontColor");
  }

  public static final Double fontSize(Map<?> md) {
    return (Double) md.get("fontSize");
  }

  public static final Boolean footer(Map<?> md) {
    return (Boolean) "Y".equals(md.get("footer"));
  }

  public static final Boolean forUpdate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("forUpdate"));
  }

  public static final Boolean forceFit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("forceFit"));
  }

  public static final Boolean forceSelection(Map<?> md) {
    return (Boolean) "Y".equals(md.get("forceSelection"));
  }

  public static final Double forceSelectionColumnWidth(Map<?> md) {
    return (Double) md.get("forceSelectionColumnWidth");
  }

  public static final String format(Map<?> md) {
    return (String) md.get("format");
  }

  public static final String formatPattern(Map<?> md) {
    return (String) md.get("formatPattern");
  }

  public static final String formula(Map<?> md) {
    return (String) md.get("formula");
  }

  public static final Boolean frame(Map<?> md) {
    return (Boolean) "Y".equals(md.get("frame"));
  }

  public static final Boolean freezeRowColumns(Map<?> md) {
    return (Boolean) "Y".equals(md.get("freezeRowColumns"));
  }

  /*
   * public static final Object fromValue(Map<?> md) { return (Object)
   * md.get("fromValue"); }
   */
  public static final String function(Map<?> md) {
    return (String) md.get("function");
  }

  public static final String ganttLineColor(Map<?> md) {
    return (String) md.get("ganttLineColor");
  }

  public static final Double ganttWidthPercent(Map<?> md) {
    return (Double) md.get("ganttWidthPercent");
  }

  public static final String gaugeBorderColor(Map<?> md) {
    return (String) md.get("gaugeBorderColor");
  }

  public static final Double gaugeBorderThickness(Map<?> md) {
    return (Double) md.get("gaugeBorderThickness");
  }

  public static final Double gaugeEndAngle(Map<?> md) {
    return (Double) md.get("gaugeEndAngle");
  }

  public static final Double gaugeFillAlpha(Map<?> md) {
    return (Double) md.get("gaugeFillAlpha");
  }

  public static final String gaugeFillColor(Map<?> md) {
    return (String) md.get("gaugeFillColor");
  }

  public static final Double gaugeInnerRadius(Map<?> md) {
    return (Double) md.get("gaugeInnerRadius");
  }

  public static final Double gaugeOriginX(Map<?> md) {
    return (Double) md.get("gaugeOriginX");
  }

  public static final Double gaugeOriginY(Map<?> md) {
    return (Double) md.get("gaugeOriginY");
  }

  public static final Double gaugeOuterRadius(Map<?> md) {
    return (Double) md.get("gaugeOuterRadius");
  }

  public static final Double gaugeRadius(Map<?> md) {
    return (Double) md.get("gaugeRadius");
  }

  public static final Double gaugeStartAngle(Map<?> md) {
    return (Double) md.get("gaugeStartAngle");
  }

  /*
   * public static final GridData gridData(Map<?> md) { return (GridData)
   * md.get("gridData"); }
   */
  /*
   * public static final List<String> gridIdList(Map<?> md) { return
   * (List<String>) md.get("gridIdList"); }
   */
  public static final String gridItemId(Map<?> md) {
    return (String) md.get("gridItemId");
  }

  public static final Boolean gridStripeRows(Map<?> md) {
    return (Boolean) "Y".equals(md.get("gridStripeRows"));
  }

  public static final Boolean groupByOnVisibleColumns(Map<?> md) {
    return (Boolean) "Y".equals(md.get("groupByOnVisibleColumns"));
  }

  public static final String groupByViewAttribute(Map<?> md) {
    return (String) md.get("groupByViewAttribute");
  }

  public static final Boolean hasHelp(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hasHelp"));
  }

  public static final String header(Map<?> md) {
    return (String) md.get("header");
  }

  public static final String headerAction(Map<?> md) {
    return (String) md.get("headerAction");
  }

  public static final String headerBgColor(Map<?> md) {
    return (String) md.get("headerBgColor");
  }

  public static final Boolean headerBold(Map<?> md) {
    return (Boolean) "Y".equals(md.get("headerBold"));
  }

  public static final String headerDoubleClickAction(Map<?> md) {
    return (String) md.get("headerDoubleClickAction");
  }

  public static final String headerFontColor(Map<?> md) {
    return (String) md.get("headerFontColor");
  }

  public static final Double headerFontSize(Map<?> md) {
    return (Double) md.get("headerFontSize");
  }

  public static final Boolean headerVisible(Map<?> md) {
    return (Boolean) "Y".equals(md.get("headerVisible"));
  }

  public static final String height(Map<?> md) {
    return (String) md.get("height");
  }

  public static final String helpText(Map<?> md) {
    return (String) md.get("helpText");
  }

  public static final Boolean hideChooseDate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideChooseDate"));
  }

  public static final Boolean hideChooseRange(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideChooseRange"));
  }

  public static final Boolean hideCollapseTool(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideCollapseTool"));
  }

  public static final Boolean hideColumn(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideColumn"));
  }

  public static final Boolean hideColumnSummaryOnExpand(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideColumnSummaryOnExpand"));
  }

  public static final Boolean hideColumnsMenuItem(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideColumnsMenuItem"));
  }

  public static final Boolean hideLabel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideLabel"));
  }

  public static final Boolean hideLabels(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideLabels"));
  }

  public static final Boolean hidePivotConfigurator(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hidePivotConfigurator"));
  }

  public static final Boolean hideRowSummary(Map<?> md) {
    return (Boolean) "Y".equals(md.get("hideRowSummary"));
  }

  public static final String hotKey(Map<?> md) {
    return (String) md.get("hotKey");
  }

  public static final Double hoverBandAlpha(Map<?> md) {
    return (Double) md.get("hoverBandAlpha");
  }

  public static final String hoverBandColor(Map<?> md) {
    return (String) md.get("hoverBandColor");
  }

  public static final String htmlText(Map<?> md) {
    return (String) md.get("htmlText");
  }

  public static final String icon(Map<?> md) {
    return (String) md.get("icon");
  }

  public static final Boolean ignoreCache(Map<?> md) {
    return (Boolean) "Y".equals(md.get("ignoreCache"));
  }

  public static final String index(Map<?> md) {
    return (String) md.get("index");
  }

  public static final String infoMessage(Map<?> md) {
    return (String) md.get("infoMessage");
  }

  public static final Double infoWindowHeight(Map<?> md) {
    return (Double) md.get("infoWindowHeight");
  }

  public static final Double infoWindowWidth(Map<?> md) {
    return (Double) md.get("infoWindowWidth");
  }

  public static final String initialSliced(Map<?> md) {
    return (String) md.get("initialSliced");
  }

  public static final Boolean initialized(Map<?> md) {
    return (Boolean) "Y".equals(md.get("initialized"));
  }

  public static final Double innerRadius(Map<?> md) {
    return (Double) md.get("innerRadius");
  }

  public static final Boolean insertAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("insertAllowed"));
  }

  public static final Boolean insertOnTop(Map<?> md) {
    return (Boolean) "Y".equals(md.get("insertOnTop"));
  }

  public static final Boolean insertSpacer(Map<?> md) {
    return (Boolean) "Y".equals(md.get("insertSpacer"));
  }

  public static final Double interval(Map<?> md) {
    return (Double) md.get("interval");
  }

  public static final Boolean ioReportPage(Map<?> md) {
    return (Boolean) "Y".equals(md.get("ioReportPage"));
  }

  public static final Boolean is3D(Map<?> md) {
    return (Boolean) "Y".equals(md.get("is3D"));
  }

  public static final Boolean isCyclicReferenced(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isCyclicReferenced"));
  }

  public static final Boolean isDebugMode(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isDebugMode"));
  }

  public static final Boolean isIgnoreDirty(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isIgnoreDirty"));
  }

  public static final Boolean isMultiAttach(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isMultiAttach"));
  }

  public static final Boolean isPrettyDate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isPrettyDate"));
  }

  public static final Boolean isShowDefaultMenu(Map<?> md) {
    return (Boolean) "Y".equals(md.get("isShowDefaultMenu"));
  }

  public static final Boolean isFixedLeft(Map<?> md) {
    return (Boolean) "Y".equals(md.get("fixedLeft"));
  }

  public static final Boolean isFixedRight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("fixedRight"));
  }

  public static final Boolean isValidateOnCommit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("validateOnCommit"));
  }

  /*
   * public static final Object item(Map<?> md) { return (Object)
   * md.get("item"); }
   */
  public static final String itemId(Map<?> md) {
    return (String) md.get("itemId");
  }

  public static final Map<Object> store(Map<?> md) {
    return (Map<Object>) md.get("store");
  }

  public static final AbstractDataStore dataStore(Map<?> md) {
    return (AbstractDataStore) md.get("dataStore");
  }

  public static final List<Record> records(Map<?> md) {
    return (List<Record>) md.get("records");
  }

  /*
   * public static final HashSet<String> itemIdSet(Map<?> md) { return
   * (HashSet<String>) md.get("itemIdSet"); }
   */
  public static final String itemName(Map<?> md) {
    return (String) md.get("itemName");
  }

  public static final String itemType(Map<?> md) {
    return (String) md.get("itemType");
  }

  public static final String pageState(Map<?> md) {
    return (String) md.get("pageState");
  }

  public static final String javaScript(Map<?> md) {
    return (String) md.get("javaScript");
  }

  public static final Boolean javaScriptLoaded(Map<?> md) {
    return (Boolean) "Y".equals(md.get("javaScriptLoaded"));
  }

  public static final String javaSnippetName(Map<?> md) {
    return (String) md.get("javaSnippetName");
  }

  public static final String jqueryFunction(Map<?> md) {
    return (String) md.get("jqueryFunction");
  }

  public static final String jqueryScript(Map<?> md) {
    return (String) md.get("jqueryScript");
  }

  public static final String json(Map<?> md) {
    return (String) md.get("json");
  }

  public static final String jsonUrl(Map<?> md) {
    return (String) md.get("jsonUrl");
  }

  public static final String keyAttribute(Map<?> md) {
    return (String) md.get("keyAttribute");
  }

  public static final String label(Map<?> md) {
    return (String) md.get("label");
  }

  public static final String labelAlign(Map<?> md) {
    return (String) md.get("labelAlign");
  }

  public static final String labelAttribute(Map<?> md) {
    return (String) md.get("labelAttribute");
  }

  public static final String labelClass(Map<?> md) {
    return (String) md.get("labelClass");
  }

  public static final String labelDisplay(Map<?> md) {
    return (String) md.get("labelDisplay");
  }

  public static final String labelDistance(Map<?> md) {
    return (String) md.get("labelDistance");
  }

  public static final Double labelPadding(Map<?> md) {
    return (Double) md.get("labelPadding");
  }

  public static final String labelSeparator(Map<?> md) {
    return (String) md.get("labelSeparator");
  }

  public static final Double labelWidth(Map<?> md) {
    return (Double) md.get("labelWidth");
  }

  /*
   * public static final Timestamp lastUpdateDate(Map<?> md) { return
   * (Timestamp) md.get("lastUpdateDate"); }
   */
  public static final Double lastUpdatedBy(Map<?> md) {
    return (Double) md.get("lastUpdatedBy");
  }

  public static final String latitudeAttribute(Map<?> md) {
    return (String) md.get("latitudeAttribute");
  }

  public static final String layout(Map<?> md) {
    return (String) md.get("layout");
  }

  public static final String layoutDataAggregateFunction(Map<?> md) {
    return (String) md.get("layoutDataAggregateFunction");
  }

  public static final Boolean layoutDataAnimCollapse(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataAnimCollapse"));
  }

  public static final Boolean layoutDataAutoExpand(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataAutoExpand"));
  }

  public static final Double layoutDataBottom(Map<?> md) {
    return (Double) md.get("layoutDataBottom");
  }

  public static final String layoutDataCheckAllCondition(Map<?> md) {
    return (String) md.get("layoutDataCheckAllCondition");
  }

  public static final String layoutDataChildDrillDownItemId(Map<?> md) {
    return (String) md.get("layoutDataChildDrillDownItemId");
  }

  public static final Boolean layoutDataCollapsed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataCollapsed"));
  }

  public static final Boolean layoutDataCollapsible(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataCollapsible"));
  }

  public static final Double layoutDataColspan(Map<?> md) {
    return (Double) md.get("layoutDataColspan");
  }

  public static final Double layoutDataColumn(Map<?> md) {
    return (Double) md.get("layoutDataColumn");
  }

  public static final String layoutDataColumnHeader(Map<?> md) {
    return (String) md.get("layoutDataColumnHeader");
  }

  public static final String layoutDataColumnHeaderPrimary(Map<?> md) {
    return (String) md.get("layoutDataColumnHeaderPrimary");
  }

  public static final String layoutDataColumnSummaryFormula(Map<?> md) {
    return (String) md.get("layoutDataColumnSummaryFormula");
  }

  public static final Boolean layoutDataFilterAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataFilterAllowed"));
  }

  public static final Boolean layoutDataForceSelection(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataForceSelection"));
  }

  public static final Boolean layoutDataFreezeColumn(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataFreezeColumn"));
  }

  public static final String layoutDataGroupByIdAttribute(Map<?> md) {
    return (String) md.get("layoutDataGroupByIdAttribute");
  }

  public static final Double layoutDataHeight(Map<?> md) {
    return (Double) md.get("layoutDataHeight");
  }

  public static final Boolean layoutDataHideFromMenu(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataHideFromMenu"));
  }

  public static final String layoutDataHorizontalAlign(Map<?> md) {
    return (String) md.get("layoutDataHorizontalAlign");
  }

  public static final Double layoutDataLeft(Map<?> md) {
    return (Double) md.get("layoutDataLeft");
  }

  public static final Double layoutDataMargin(Map<?> md) {
    return (Double) md.get("layoutDataMargin");
  }

  public static final Double layoutDataMax(Map<?> md) {
    return (Double) md.get("layoutDataMax");
  }

  public static final Double layoutDataMin(Map<?> md) {
    return (Double) md.get("layoutDataMin");
  }

  public static final Double layoutDataMinimumLengthForTooltip(Map<?> md) {
    return (Double) md.get("layoutDataMinimumLengthForTooltip");
  }

  public static final String layoutDataOrderByAttribute(Map<?> md) {
    return (String) md.get("layoutDataOrderByAttribute");
  }

  public static final String layoutDataOrderByFormat(Map<?> md) {
    return (String) md.get("layoutDataOrderByFormat");
  }

  public static final String layoutDataOrderByValue(Map<?> md) {
    return (String) md.get("layoutDataOrderByValue");
  }

  public static final Double layoutDataPadding(Map<?> md) {
    return (Double) md.get("layoutDataPadding");
  }

  public static final Boolean layoutDataPasteAsRowsAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataPasteAsRowsAllowed"));
  }

  public static final String layoutDataRegion(Map<?> md) {
    return (String) md.get("layoutDataRegion");
  }

  public static final Boolean layoutDataResizable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataResizable"));
  }

  public static final Double layoutDataRight(Map<?> md) {
    return (Double) md.get("layoutDataRight");
  }

  public static final Double layoutDataRow(Map<?> md) {
    return (Double) md.get("layoutDataRow");
  }

  public static final String layoutDataRowSummaryFunction(Map<?> md) {
    return (String) md.get("layoutDataRowSummaryFunction");
  }

  public static final Double layoutDataRowspan(Map<?> md) {
    return (Double) md.get("layoutDataRowspan");
  }

  public static final String layoutDataSelectionDisableCondition(Map<?> md) {
    return (String) md.get("layoutDataSelectionDisableCondition");
  }

  public static final Boolean layoutDataShowSummary(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataShowSummary"));
  }

  public static final Boolean layoutDataShowTooltip(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataShowTooltip"));
  }

  public static final Double layoutDataSize(Map<?> md) {
    return (Double) md.get("layoutDataSize");
  }

  public static final Boolean layoutDataSortAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataSortAllowed"));
  }

  public static final Boolean layoutDataSplit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataSplit"));
  }

  public static final String layoutDataStyleClass(Map<?> md) {
    return (String) md.get("layoutDataStyleClass");
  }

  public static final String layoutDataTooltipTemplate(Map<?> md) {
    return (String) md.get("layoutDataTooltipTemplate");
  }

  public static final Double layoutDataTop(Map<?> md) {
    return (Double) md.get("layoutDataTop");
  }

  public static final Boolean layoutDataTreeColumn(Map<?> md) {
    return (Boolean) "Y".equals(md.get("layoutDataTreeColumn"));
  }

  public static final String layoutDataUnCheckAllCondition(Map<?> md) {
    return (String) md.get("layoutDataUnCheckAllCondition");
  }

  public static final String layoutDataVerticalAlign(Map<?> md) {
    return (String) md.get("layoutDataVerticalAlign");
  }

  public static final Double layoutDataWidth(Map<?> md) {
    return (Double) md.get("layoutDataWidth");
  }

  public static final String leafIcon(Map<?> md) {
    return (String) md.get("leafIcon");
  }

  /*
   * public static final double level(Map<?> md) { return (double)
   * md.get("level"); }
   */
  public static final String level1Attribute(Map<?> md) {
    return (String) md.get("level1Attribute");
  }

  public static final String level2Attribute(Map<?> md) {
    return (String) md.get("level2Attribute");
  }

  public static final String level3Attribute(Map<?> md) {
    return (String) md.get("level3Attribute");
  }

  public static final String level4Attribute(Map<?> md) {
    return (String) md.get("level4Attribute");
  }

  public static final String level5Attribute(Map<?> md) {
    return (String) md.get("level5Attribute");
  }

  public static final String lineColor(Map<?> md) {
    return (String) md.get("lineColor");
  }

  public static final String lineEndValue(Map<?> md) {
    return (String) md.get("lineEndValue");
  }

  public static final String lineStartValueExpression(Map<?> md) {
    return (String) md.get("lineStartValueExpression");
  }

  public static final String lineStartValueFunction(Map<?> md) {
    return (String) md.get("lineStartValueFunction");
  }

  public static final String linkToken(Map<?> md) {
    return (String) md.get("linkToken");
  }

  public static final Boolean liveView(Map<?> md) {
    return (Boolean) "Y".equals(md.get("liveView"));
  }

  public static final Boolean loadMask(Map<?> md) {
    return (Boolean) "Y".equals(md.get("loadMask"));
  }

  public static final Boolean localFilter(Map<?> md) {
    return (Boolean) "Y".equals(md.get("localFilter"));
  }

  public static final Boolean locked(Map<?> md) {
    return (Boolean) "Y".equals(md.get("locked"));
  }

  public static final String longitudeAttribute(Map<?> md) {
    return (String) md.get("longitudeAttribute");
  }

  public static final String lovDataSource(Map<?> md) {
    return (String) md.get("lovDataSource");
  }

  public static final String lovDisplayAttributes(Map<?> md) {
    return (String) md.get("lovDisplayAttributes");
  }

  public static final Double lovHeight(Map<?> md) {
    return (Double) md.get("lovHeight");
  }

  public static final String lovMaping(Map<?> md) {
    return (String) md.get("lovMaping");
  }

  public static final String lovOrderByClause(Map<?> md) {
    return (String) md.get("lovOrderByClause");
  }

  public static final String lovWhereClause(Map<?> md) {
    return (String) md.get("lovWhereClause");
  }

  public static final Double lovWidth(Map<?> md) {
    return (Double) md.get("lovWidth");
  }

  public static final Double lowerLimit(Map<?> md) {
    return (Double) md.get("lowerLimit");
  }

  public static final String majorTMColor(Map<?> md) {
    return (String) md.get("majorTMColor");
  }

  public static final Double majorTMHeight(Map<?> md) {
    return (Double) md.get("majorTMHeight");
  }

  public static final Double majorTMNumber(Map<?> md) {
    return (Double) md.get("majorTMNumber");
  }

  public static final Double majorTMThickness(Map<?> md) {
    return (Double) md.get("majorTMThickness");
  }

  public static final Boolean makeDirty(Map<?> md) {
    return (Boolean) "Y".equals(md.get("makeDirty"));
  }

  public static final Boolean makeNewRecordsDirty(Map<?> md) {
    return (Boolean) "Y".equals(md.get("makeNewRecordsDirty"));
  }

  public static final String mandatoryForSearch(Map<?> md) {
    return (String) md.get("mandatoryForSearch");
  }

  public static final Double margin(Map<?> md) {
    return (Double) md.get("margin");
  }

  public static final String markerBorderColor(Map<?> md) {
    return (String) md.get("markerBorderColor");
  }

  public static final String markerColor(Map<?> md) {
    return (String) md.get("markerColor");
  }

  public static final Double markerRadius(Map<?> md) {
    return (Double) md.get("markerRadius");
  }

  public static final String markerTooltext(Map<?> md) {
    return (String) md.get("markerTooltext");
  }

  public static final Double maxBars(Map<?> md) {
    return (Double) md.get("maxBars");
  }

  public static final Double maxColWidth(Map<?> md) {
    return (Double) md.get("maxColWidth");
  }

  public static final Double maxFreezeColumnsWidth(Map<?> md) {
    return (Double) md.get("maxFreezeColumnsWidth");
  }

  public static final Double maxFunnels(Map<?> md) {
    return (Double) md.get("maxFunnels");
  }

  public static final Double maxHeight(Map<?> md) {
    return (Double) md.get("maxHeight");
  }

  public static final Double maxLength(Map<?> md) {
    return (Double) md.get("maxLength");
  }

  public static final Double maxListHeight(Map<?> md) {
    return (Double) md.get("maxListHeight");
  }

  public static final Double maxPies(Map<?> md) {
    return (Double) md.get("maxPies");
  }

  public static final int maxRows(Map<?> md) {
    if (!md.has("maxRows") || md.get("maxRows") == null) {
      return 20;
    }
    Number d = (Number) md.get("maxRows");
    return d.intValue();
  }

  public static final String executeCountSql(Map<?> md) {
    if (md.has("executeCountSql") && "Y".equals(md.get("executeCountSql"))) {
      return "Y";
    }
    return "N";
  }
  
  public static final String executeDistinctSql(Map<?> md) {
    if (md.has("executeDistinctSql") && "Y".equals(md.get("executeDistinctSql"))) {
      return "Y";
    }
    return "N";
  }

  public static final Double maxValue(Map<?> md) {
    return (Double) md.get("maxValue");
  }

  public static final Double maxZoom(Map<?> md) {
    return (Double) md.get("maxZoom");
  }

  public static final Boolean remoteFilter(Map<?> md) {
    return (Boolean) "Y".equals(md.get("remoteFilter"));
  }

  public static final Boolean cacheResults(Map<?> md) {
    return (Boolean) "Y".equals(md.get("cacheResults"));
  }

  public static final Boolean maximizable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("maximizable"));
  }

  public static final String menuTextStyleClass(Map<?> md) {
    return (String) md.get("menuTextStyleClass");
  }

  public static final Boolean merge(Map<?> md) {
    return (Boolean) "Y".equals(md.get("merge"));
  }

  public static final String message(Map<?> md) {
    return (String) md.get("message");
  }

  public static final String messageBoxType(Map<?> md) {
    return (String) md.get("messageBoxType");
  }

  public static final String messagePrefix(Map<?> md) {
    return (String) md.get("messagePrefix");
  }

  public static final Double minCharsForSearch(Map<?> md) {
    return (Double) md.get("minCharsForSearch");
  }

  public static final Double minLength(Map<?> md) {
    return (Double) md.get("minLength");
  }

  public static final Double minListWidth(Map<?> md) {
    return (Double) md.get("minListWidth");
  }

  public static final Double minTabWidth(Map<?> md) {
    return (Double) md.get("minTabWidth");
  }

  public static final Double minValue(Map<?> md) {
    return (Double) md.get("minValue");
  }

  public static final String minorTMColor(Map<?> md) {
    return (String) md.get("minorTMColor");
  }

  public static final Double minorTMNumber(Map<?> md) {
    return (Double) md.get("minorTMNumber");
  }

  public static final Boolean modal(Map<?> md) {
    return (Boolean) "Y".equals(md.get("modal"));
  }

  public static final Boolean multiAttach(Map<?> md) {
    return (Boolean) "Y".equals(md.get("multiAttach"));
  }

  public static final Boolean multiSelectionEditable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("multiSelectionEditable"));
  }

  public static final Boolean newRowOnTab(Map<?> md) {
    return (Boolean) "Y".equals(md.get("newRowOnTab"));
  }

  public static final Boolean newRows(Map<?> md) {
    return (Boolean) "Y".equals(md.get("newRows"));
  }

  public static final String nextItemIdToFocus(Map<?> md) {
    return (String) md.get("nextItemIdToFocus");
  }

  public static final Boolean numberValue(Map<?> md) {
    return (Boolean) "Y".equals(md.get("numberValue"));
  }

  public static final String objectUid(Map<?> md) {
    return (String) md.get("objectUid");
  }

  /*
   * public static final Object oldValue(Map<?> md) { return (Object)
   * md.get("oldValue"); }
   */
  public static final Boolean openNewWindow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("openNewWindow"));
  }

  public static final String options(Map<?> md) {
    return (String) md.get("options");
  }

  public static final String orderByClause(Map<?> md) {
    return (String) md.get("orderByClause");
  }

  public static final String orderByValue(Map<?> md) {
    return (String) md.get("orderByValue");
  }

  public static final Double orgId(Map<?> md) {
    return (Double) md.get("orgId");
  }

  public static final String orientation(Map<?> md) {
    return (String) md.get("orientation");
  }

  public static final Boolean overlapColumns(Map<?> md) {
    return (Boolean) "Y".equals(md.get("overlapColumns"));
  }

  public static final Boolean overrideReadOnlyStyle(Map<?> md) {
    return (Boolean) "Y".equals(md.get("overrideReadOnlyStyle"));
  }

  public static final Double ownerId(Map<?> md) {
    return (Double) md.get("ownerId");
  }

  public static final Double padding(Map<?> md) {
    return (Double) md.get("padding");
  }

  /*
   * public static final List<ItemData> pageActiveEvents(Map<?> md) { return
   * (List<ItemData>) md.get("pageActiveEvents"); }
   */
  /*
   * public static final PageData pageData(Map<?> md) { return (PageData)
   * md.get("pageData"); }
   */
  /*
   * public static final List<String> pageHotKeysList(Map<?> md) { return
   * (List<String>) md.get("pageHotKeysList"); }
   */
  public static final Boolean pageLevelHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("pageLevelHeader"));
  }

  public static final Boolean pageLevelTabs(Map<?> md) {
    return (Boolean) "Y".equals(md.get("pageLevelTabs"));
  }

  public static final String pageName(Map<?> md) {
    return (String) md.get("pageName");
  }

  public static final Double pageOrgId(Map<?> md) {
    return (Double) md.get("pageOrgId");
  }

  public static final String pageUid(Map<?> md) {
    return (String) md.get("pageUid");
  }

  /*
   * public static final int pageWeight(Map<?> md) { return (int)
   * md.get("pageWeight"); }
   */
  public static final String palette(Map<?> md) {
    return (String) md.get("palette");
  }

  public static final String paletteColors(Map<?> md) {
    return (String) md.get("paletteColors");
  }

  public static final String paletteThemeColor(Map<?> md) {
    return (String) md.get("paletteThemeColor");
  }

  public static final Double paneDuration(Map<?> md) {
    return (Double) md.get("paneDuration");
  }

  public static final String paneDurationUnit(Map<?> md) {
    return (String) md.get("paneDurationUnit");
  }

  public static final String parameter1(Map<?> md) {
    return (String) md.get("parameter1");
  }

  public static final String parameter2(Map<?> md) {
    return (String) md.get("parameter2");
  }

  public static final String parentDataSource(Map<?> md) {
    return (String) md.get("parentDataSource");
  }

  public static final String parentDataSourceItemId(Map<?> md) {
    return (String) md.get("parentDataSourceItemId");
  }

  public static final String parentId(Map<?> md) {
    return (String) md.get("parentId");
  }

  public static final String parentItemId(Map<?> md) {
    return (String) md.get("parentItemId");
  }

  public static final String parentUnique(Map<?> md) {
    return (String) md.get("parentUnique");
  }

  /*
   * public static final Object parentVersion(Map<?> md) { return (Object)
   * md.get("parentVersion"); }
   */
  public static final String parentYAxis(Map<?> md) {
    return (String) md.get("parentYAxis");
  }

  /*
   * public static final List<ItemData> partialList(Map<?> md) { return
   * (List<ItemData>) md.get("partialList"); }
   */
  public static final Boolean password(Map<?> md) {
    return (Boolean) "Y".equals(md.get("password"));
  }

  public static final Double patchId(Map<?> md) {
    return (Double) md.get("patchId");
  }

  public static final String patchStatus(Map<?> md) {
    return (String) md.get("patchStatus");
  }

  public static final Boolean pause(Map<?> md) {
    return (Boolean) "Y".equals(md.get("pause"));
  }

  public static final Double pauseMilliSeconds(Map<?> md) {
    return (Double) md.get("pauseMilliSeconds");
  }

  public static final String penColor(Map<?> md) {
    return (String) md.get("penColor");
  }

  public static final Boolean performContainsSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("performContainsSearch"));
  }

  public static final String period(Map<?> md) {
    return (String) md.get("period");
  }

  public static final Boolean personalizable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("personalizable"));
  }

  public static final Double pieYScale(Map<?> md) {
    return (Double) md.get("pieYScale");
  }

  public static final Boolean pinned(Map<?> md) {
    return (Boolean) "Y".equals(md.get("pinned"));
  }

  public static final Double pivotRadius(Map<?> md) {
    return (Double) md.get("pivotRadius");
  }

  public static final Boolean placeValuesInside(Map<?> md) {
    return (Boolean) "Y".equals(md.get("placeValuesInside"));
  }

  public static final Boolean plain(Map<?> md) {
    return (Boolean) "Y".equals(md.get("plain"));
  }

  public static final Boolean plotAsDot(Map<?> md) {
    return (Boolean) "Y".equals(md.get("plotAsDot"));
  }

  public static final String plotBorderColor(Map<?> md) {
    return (String) md.get("plotBorderColor");
  }

  public static final Double plotFillAlpha(Map<?> md) {
    return (Double) md.get("plotFillAlpha");
  }

  public static final String plotFillColor(Map<?> md) {
    return (String) md.get("plotFillColor");
  }

  public static final Double plotFillPercent(Map<?> md) {
    return (Double) md.get("plotFillPercent");
  }

  public static final Boolean populateDefaultRow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("populateDefaultRow"));
  }

  public static final Double populateNumberOfDefaultRows(Map<?> md) {
    return (Double) md.get("populateNumberOfDefaultRows");
  }

  public static final Double popupHeight(Map<?> md) {
    return (Double) md.get("popupHeight");
  }

  public static final String popupItemId(Map<?> md) {
    return (String) md.get("popupItemId");
  }

  public static final Double popupWidth(Map<?> md) {
    return (Double) md.get("popupWidth");
  }

  /*
   * public static final List<PortletConfigsData> portletConfigs(Map<?> md) {
   * return (List<PortletConfigsData>) md.get("portletConfigs"); }
   */
  public static final String position(Map<?> md) {
    return (String) md.get("position");
  }

  public static final String positionAlignToUiItemId(Map<?> md) {
    return (String) md.get("positionAlignToUiItemId");
  }

  public static final Double positionAlignToXOffset(Map<?> md) {
    return (Double) md.get("positionAlignToXOffset");
  }

  public static final Double positionAlignToYOffset(Map<?> md) {
    return (Double) md.get("positionAlignToYOffset");
  }

  public static final String positionAlignment(Map<?> md) {
    return (String) md.get("positionAlignment");
  }

  public static final Boolean preCompileExpressions(Map<?> md) {
    return (Boolean) "Y".equals(md.get("preCompileExpressions"));
  }

  public static final Boolean prettyDate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("prettyDate"));
  }

  public static final Boolean preventScrollbars(Map<?> md) {
    return (Boolean) "Y".equals(md.get("preventScrollbars"));
  }

  public static final String primaryHeader(Map<?> md) {
    return (String) md.get("primaryHeader");
  }

  public static final String primaryYAxisLabel(Map<?> md) {
    return (String) md.get("primaryYAxisLabel");
  }

  public static final String primaryYAxisMaxValue(Map<?> md) {
    return (String) md.get("primaryYAxisMaxValue");
  }

  public static final String primaryYAxisMinValue(Map<?> md) {
    return (String) md.get("primaryYAxisMinValue");
  }

  public static final String processBgColor(Map<?> md) {
    return (String) md.get("processBgColor");
  }

  public static final Boolean processBold(Map<?> md) {
    return (Boolean) "Y".equals(md.get("processBold"));
  }

  public static final String processFontColor(Map<?> md) {
    return (String) md.get("processFontColor");
  }

  public static final String processFontSize(Map<?> md) {
    return (String) md.get("processFontSize");
  }

  public static final String processHeaderBgColor(Map<?> md) {
    return (String) md.get("processHeaderBgColor");
  }

  public static final String processHeaderFontColor(Map<?> md) {
    return (String) md.get("processHeaderFontColor");
  }

  public static final String processHeaderFontSize(Map<?> md) {
    return (String) md.get("processHeaderFontSize");
  }

  public static final String processHeaderText(Map<?> md) {
    return (String) md.get("processHeaderText");
  }

  public static final String processId(Map<?> md) {
    return (String) md.get("processId");
  }

  public static final String processLabel(Map<?> md) {
    return (String) md.get("processLabel");
  }

  public static final String profilePicUrlAttribute(Map<?> md) {
    return (String) md.get("profilePicUrlAttribute");
  }

  public static final Double propN1(Map<?> md) {
    return (Double) md.get("propN1");
  }

  public static final Double propN10(Map<?> md) {
    return (Double) md.get("propN10");
  }

  public static final Double propN2(Map<?> md) {
    return (Double) md.get("propN2");
  }

  public static final Double propN3(Map<?> md) {
    return (Double) md.get("propN3");
  }

  public static final Double propN4(Map<?> md) {
    return (Double) md.get("propN4");
  }

  public static final Double propN5(Map<?> md) {
    return (Double) md.get("propN5");
  }

  public static final Double propN6(Map<?> md) {
    return (Double) md.get("propN6");
  }

  public static final Double propN7(Map<?> md) {
    return (Double) md.get("propN7");
  }

  public static final Double propN8(Map<?> md) {
    return (Double) md.get("propN8");
  }

  public static final Double propN9(Map<?> md) {
    return (Double) md.get("propN9");
  }

  public static final String propV11(Map<?> md) {
    return (String) md.get("propV11");
  }

  public static final String propV110(Map<?> md) {
    return (String) md.get("propV110");
  }

  public static final String propV111(Map<?> md) {
    return (String) md.get("propV111");
  }

  public static final String propV112(Map<?> md) {
    return (String) md.get("propV112");
  }

  public static final String propV113(Map<?> md) {
    return (String) md.get("propV113");
  }

  public static final String propV114(Map<?> md) {
    return (String) md.get("propV114");
  }

  public static final String propV115(Map<?> md) {
    return (String) md.get("propV115");
  }

  public static final String propV116(Map<?> md) {
    return (String) md.get("propV116");
  }

  public static final String propV117(Map<?> md) {
    return (String) md.get("propV117");
  }

  public static final String propV118(Map<?> md) {
    return (String) md.get("propV118");
  }

  public static final String propV119(Map<?> md) {
    return (String) md.get("propV119");
  }

  public static final String propV12(Map<?> md) {
    return (String) md.get("propV12");
  }

  public static final String propV120(Map<?> md) {
    return (String) md.get("propV120");
  }

  public static final String propV121(Map<?> md) {
    return (String) md.get("propV121");
  }

  public static final String propV122(Map<?> md) {
    return (String) md.get("propV122");
  }

  public static final String propV123(Map<?> md) {
    return (String) md.get("propV123");
  }

  public static final String propV124(Map<?> md) {
    return (String) md.get("propV124");
  }

  public static final String propV125(Map<?> md) {
    return (String) md.get("propV125");
  }

  public static final String propV13(Map<?> md) {
    return (String) md.get("propV13");
  }

  public static final String propV14(Map<?> md) {
    return (String) md.get("propV14");
  }

  public static final String propV15(Map<?> md) {
    return (String) md.get("propV15");
  }

  public static final String propV16(Map<?> md) {
    return (String) md.get("propV16");
  }

  public static final String propV17(Map<?> md) {
    return (String) md.get("propV17");
  }

  public static final String propV18(Map<?> md) {
    return (String) md.get("propV18");
  }

  public static final String propV19(Map<?> md) {
    return (String) md.get("propV19");
  }

  public static final String propV301(Map<?> md) {
    return (String) md.get("propV301");
  }

  public static final String propV3010(Map<?> md) {
    return (String) md.get("propV3010");
  }

  public static final String propV3011(Map<?> md) {
    return (String) md.get("propV3011");
  }

  public static final String propV3012(Map<?> md) {
    return (String) md.get("propV3012");
  }

  public static final String propV3013(Map<?> md) {
    return (String) md.get("propV3013");
  }

  public static final String propV3014(Map<?> md) {
    return (String) md.get("propV3014");
  }

  public static final String propV3015(Map<?> md) {
    return (String) md.get("propV3015");
  }

  public static final String propV3016(Map<?> md) {
    return (String) md.get("propV3016");
  }

  public static final String propV3017(Map<?> md) {
    return (String) md.get("propV3017");
  }

  public static final String propV3018(Map<?> md) {
    return (String) md.get("propV3018");
  }

  public static final String propV3019(Map<?> md) {
    return (String) md.get("propV3019");
  }

  public static final String propV302(Map<?> md) {
    return (String) md.get("propV302");
  }

  public static final String propV3020(Map<?> md) {
    return (String) md.get("propV3020");
  }

  public static final String propV3021(Map<?> md) {
    return (String) md.get("propV3021");
  }

  public static final String propV3022(Map<?> md) {
    return (String) md.get("propV3022");
  }

  public static final String propV3023(Map<?> md) {
    return (String) md.get("propV3023");
  }

  public static final String propV3024(Map<?> md) {
    return (String) md.get("propV3024");
  }

  public static final String propV3025(Map<?> md) {
    return (String) md.get("propV3025");
  }

  public static final String propV303(Map<?> md) {
    return (String) md.get("propV303");
  }

  public static final String propV304(Map<?> md) {
    return (String) md.get("propV304");
  }

  public static final String propV305(Map<?> md) {
    return (String) md.get("propV305");
  }

  public static final String propV306(Map<?> md) {
    return (String) md.get("propV306");
  }

  public static final String propV307(Map<?> md) {
    return (String) md.get("propV307");
  }

  public static final String propV308(Map<?> md) {
    return (String) md.get("propV308");
  }

  public static final String propV309(Map<?> md) {
    return (String) md.get("propV309");
  }

  public static final String propertyName(Map<?> md) {
    return (String) md.get("propertyName");
  }

  public static final Boolean published(Map<?> md) {
    return (Boolean) "Y".equals(md.get("published"));
  }

  public static final Boolean queryAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("queryAllowed"));
  }

  public static final String queryResultContainerItemId(Map<?> md) {
    return (String) md.get("queryResultContainerItemId");
  }

  public static final Double radius(Map<?> md) {
    return (Double) md.get("radius");
  }

  public static final Boolean reQuery(Map<?> md) {
    return (Boolean) "Y".equals(md.get("reQuery"));
  }

  public static final Boolean reRender(Map<?> md) {
    return (Boolean) "Y".equals(md.get("reRender"));
  }

  public static final Boolean readOnly(Map<?> md) {
    return (Boolean) "Y".equals(md.get("readOnly"));
  }

  public static final Boolean readOnlyPage(Map<?> md) {
    return (Boolean) "Y".equals(md.get("readOnlyPage"));
  }

  public static final Boolean recreateComponent(Map<?> md) {
    return (Boolean) "Y".equals(md.get("recreateComponent"));
  }

  public static final String referPageUid(Map<?> md) {
    return (String) md.get("referPageUid");
  }

  public static final String referenceItem(Map<?> md) {
    return (String) md.get("referenceItem");
  }

  public static final String referenceItemId(Map<?> md) {
    return (String) md.get("referenceItemId");
  }

  public static final String referenceLatitude(Map<?> md) {
    return (String) md.get("referenceLatitude");
  }

  public static final String referenceLongitude(Map<?> md) {
    return (String) md.get("referenceLongitude");
  }

  public static final String referencePage(Map<?> md) {
    return (String) md.get("referencePage");
  }

  public static final String referencePageCode(Map<?> md) {
    return (String) md.get("referencePageCode");
  }

  public static final String referencePageUid(Map<?> md) {
    return (String) md.get("referencePageUid");
  }

  public static final Boolean refreshOnParentCommit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("refreshOnParentCommit"));
  }

  public static final Boolean refreshable(Map<?> md) {
    return (Boolean) "Y".equals(md.get("refreshable"));
  }

  public static final String regex(Map<?> md) {
    return (String) md.get("regex");
  }

  public static final Boolean removeResultOnClearSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("removeResultOnClearSearch"));
  }

  public static final Boolean renderAsLabels(Map<?> md) {
    return (Boolean) "Y".equals(md.get("renderAsLabels"));
  }

  public static final Double reportId(Map<?> md) {
    return (Double) md.get("reportId");
  }

  public static final Boolean reportPage(Map<?> md) {
    return (Boolean) "Y".equals(md.get("reportPage"));
  }

  public static final Boolean required(Map<?> md) {
    return (Boolean) "Y".equals(md.get("required"));
  }

  public static final Boolean resizeTabs(Map<?> md) {
    return (Boolean) "Y".equals(md.get("resizeTabs"));
  }

  public static final Boolean restrictBlindQuery(Map<?> md) {
    return (Boolean) "Y".equals(md.get("restrictBlindQuery"));
  }

  public static final Boolean retainActiveRecordOnReferesh(Map<?> md) {
    return (Boolean) "Y".equals(md.get("retainActiveRecordOnReferesh"));
  }

  public static final Boolean retainActiveRecordOnRefresh(Map<?> md) {
    return (Boolean) "Y".equals(md.get("retainActiveRecordOnRefresh"));
  }

  public static final Boolean retainPageCache(Map<?> md) {
    return (Boolean) "Y".equals(md.get("retainPageCache"));
  }

  public static final String returnValueAttribute(Map<?> md) {
    return (String) md.get("returnValueAttribute");
  }

  public static final Boolean revertOnFailure(Map<?> md) {
    return (Boolean) "Y".equals(md.get("revertOnFailure"));
  }

  /*
   * public static final int row(Map<?> md) { return (int) md.get("row"); }
   */
  public static final String rowColumnColors(Map<?> md) {
    return (String) md.get("rowColumnColors");
  }

  public static final String rowStyleClass(Map<?> md) {
    return (String) md.get("rowStyleClass");
  }

  public static final String rows(Map<?> md) {
    return (String) md.get("rows");
  }

  /*
   * public static final List<UIRule> rules(Map<?> md) { return (List<UIRule>)
   * md.get("rules"); }
   */
  public static final String script(Map<?> md) {
    return (String) md.get("script");
  }

  public static final Double scrollDuration(Map<?> md) {
    return (Double) md.get("scrollDuration");
  }

  public static final String scrollMode(Map<?> md) {
    return (String) md.get("scrollMode");
  }

  public static final Boolean scrolling(Map<?> md) {
    return (Boolean) "Y".equals(md.get("scrolling"));
  }

  public static final String searchAction(Map<?> md) {
    return (String) md.get("searchAction");
  }

  public static final String searchButtonsStyle(Map<?> md) {
    return (String) md.get("searchButtonsStyle");
  }

  public static final String searchIconStyle(Map<?> md) {
    return (String) md.get("searchIconStyle");
  }

  public static final String searchPopupStyle(Map<?> md) {
    return (String) md.get("searchPopupStyle");
  }

  public static final String secondaryYAxisFormat(Map<?> md) {
    return (String) md.get("secondaryYAxisFormat");
  }

  public static final String secondaryYAxisLabel(Map<?> md) {
    return (String) md.get("secondaryYAxisLabel");
  }

  public static final String secondaryYAxisMaxValue(Map<?> md) {
    return (String) md.get("secondaryYAxisMaxValue");
  }

  public static final String secondaryYAxisMinValue(Map<?> md) {
    return (String) md.get("secondaryYAxisMinValue");
  }

  public static final Boolean select(Map<?> md) {
    return (Boolean) "Y".equals(md.get("select"));
  }

  public static final String selectMapping(Map<?> md) {
    return (String) md.get("selectMapping");
  }

  public static final Boolean selectOnEnterKey(Map<?> md) {
    return (Boolean) "Y".equals(md.get("selectOnEnterKey"));
  }

  public static final Boolean selectOnFocus(Map<?> md) {
    return (Boolean) "Y".equals(md.get("selectOnFocus"));
  }

  public static final Boolean selectOnTab(Map<?> md) {
    return (Boolean) "Y".equals(md.get("selectOnTab"));
  }

  public static final String selectedLabelClass(Map<?> md) {
    return (String) md.get("selectedLabelClass");
  }

  public static final String selectionChangeListener(Map<?> md) {
    return (String) md.get("selectionChangeListener");
  }

  public static final String selectionDisableCondition(Map<?> md) {
    return (String) md.get("selectionDisableCondition");
  }

  public static final String selectionMode(Map<?> md) {
    return (String) md.get("selectionMode");
  }

  public static final String selector(Map<?> md) {
    return (String) md.get("selector");
  }

  public static final Boolean sendChangedAttributesToServer(Map<?> md) {
    return (Boolean) "Y".equals(md.get("sendChangedAttributesToServer"));
  }

  public static final Double seqNo(Map<?> md) {
    return (Double) md.get("seqNo");
  }

  public static final String seriesName(Map<?> md) {
    return (String) md.get("seriesName");
  }

  public static final Boolean serverValidateOnChange(Map<?> md) {
    return (Boolean) "Y".equals(md.get("serverValidateOnChange"));
  }

  public static final Boolean serverValidateOnCreate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("serverValidateOnCreate"));
  }

  public static final Double sheetLimit(Map<?> md) {
    return (Double) md.get("sheetLimit");
  }

  public static final String sheetName(Map<?> md) {
    return (String) md.get("sheetName");
  }

  public static final Boolean showAdvancedSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAdvancedSearch"));
  }

  public static final Boolean showAlertForUnsavedChanges(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAlertForUnsavedChanges"));
  }

  public static final Boolean showAlternateHGridColor(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAlternateHGridColor"));
  }

  public static final Boolean showAsColumns(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAsColumns"));
  }

  public static final Boolean showAsDoughnut(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAsDoughnut"));
  }

  public static final Boolean showAtPageLevel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showAtPageLevel"));
  }

  public static final Boolean showBorder(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showBorder"));
  }

  public static final Boolean showCanvasBg(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showCanvasBg"));
  }

  public static final Boolean showClusters(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showClusters"));
  }

  public static final Boolean showColumnLines(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showColumnLines"));
  }

  public static final Boolean showCommitMessage(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showCommitMessage"));
  }

  public static final Boolean showDefaultMenu(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showDefaultMenu"));
  }

  public static final Boolean showDrillDownColumnSummary(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showDrillDownColumnSummary"));
  }

  public static final Boolean showEndDate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showEndDate"));
  }

  public static final Boolean showGaugeBorder(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showGaugeBorder"));
  }

  public static final Boolean showHoverBand(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showHoverBand"));
  }

  public static final Boolean showIn2D(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showIn2D"));
  }

  public static final Boolean showInMetrics(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showInMetrics"));
  }

  public static final Boolean showLabelOnRight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showLabelOnRight"));
  }

  public static final Boolean showLegend(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showLegend"));
  }

  public static final Boolean showLegendOnRight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showLegendOnRight"));
  }

  public static final Boolean showMandatoryIconOnHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showMandatoryIconOnHeader"));
  }

  public static final Boolean showMapTypeControl(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showMapTypeControl"));
  }

  public static final Boolean showMoreLink(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showMoreLink"));
  }

  public static final Boolean showNotNullValues(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showNotNullValues"));
  }

  public static final Boolean showOnHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnHeader"));
  }

  public static final Boolean showOnInsert(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnInsert"));
  }

  public static final Boolean showOnMouseOver(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnMouseOver"));
  }

  public static final Boolean showOnRightClick(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnRightClick"));
  }

  public static final Boolean showOnTop(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnTop"));
  }

  public static final Boolean showOnUpdate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOnUpdate"));
  }

  public static final Boolean showOverRow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showOverRow"));
  }

  public static final Boolean showPageCount(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showPageCount"));
  }

  public static final Boolean showPercentLabel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showPercentLabel"));
  }

  public static final Boolean showPercentValues(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showPercentValues"));
  }

  public static final Boolean showPeriods(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showPeriods"));
  }

  public static final Boolean showPlotBorder(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showPlotBorder"));
  }

  public static final Boolean showRangeSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showRangeSearch"));
  }

  public static final Boolean showRowNumber(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showRowNumber"));
  }

  public static final Boolean showSearchOnHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSearchOnHeader"));
  }

  public static final Boolean showSelectAll(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSelectAll"));
  }

  public static final Boolean showSequenceRowNumber(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSequenceRowNumber"));
  }

  public static final Boolean showSimpleSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSimpleSearch"));
  }

  public static final Boolean showSingleChildOnSameLevel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSingleChildOnSameLevel"));
  }

  public static final Boolean showSlackAsFill(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSlackAsFill"));
  }

  public static final Boolean showSmartDateSearch(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSmartDateSearch"));
  }

  public static final Boolean showStacked(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showStacked"));
  }

  public static final Boolean showStartDate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showStartDate"));
  }

  public static final Boolean showStatusBar(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showStatusBar"));
  }

  public static final Boolean showSum(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSum"));
  }

  public static final Boolean showSummary(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showSummary"));
  }

  public static final Boolean showTaskLabel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showTaskLabel"));
  }

  public static final Boolean showTickValues(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showTickValues"));
  }

  public static final Boolean showToolTip(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showToolTip"));
  }

  public static final Boolean showToolbar(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showToolbar"));
  }

  public static final Boolean showValueWithColorLabel(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showValueWithColorLabel"));
  }

  public static final Boolean showValues(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showValues"));
  }

  public static final Boolean showWeekly(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showWeekly"));
  }

  public static final Boolean showWrapperHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showWrapperHeader"));
  }

  public static final Boolean showZoomControl(Map<?> md) {
    return (Boolean) "Y".equals(md.get("showZoomControl"));
  }

  public static final Boolean silentCommit(Map<?> md) {
    return (Boolean) "Y".equals(md.get("silentCommit"));
  }

  public static final Boolean silentServerValidate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("silentServerValidate"));
  }

  public static final Boolean simpleSearchField(Map<?> md) {
    return (Boolean) "Y".equals(md.get("simpleSearchField"));
  }

  public static final String simpleValues(Map<?> md) {
    return (String) md.get("simpleValues");
  }

  public static final Boolean singleRecord(Map<?> md) {
    return (Boolean) "Y".equals(md.get("singleRecord"));
  }

  public static final Boolean singleton(Map<?> md) {
    return (Boolean) "Y".equals(md.get("singleton"));
  }

  /*
   * public static final int sizeX(Map<?> md) { return (int) md.get("sizeX"); }
   */
  /*
   * public static final int sizeY(Map<?> md) { return (int) md.get("sizeY"); }
   */
  public static final String slackFillColor(Map<?> md) {
    return (String) md.get("slackFillColor");
  }

  public static final Boolean slantLabels(Map<?> md) {
    return (Boolean) "Y".equals(md.get("slantLabels"));
  }

  public static final String smartDateOptions(Map<?> md) {
    return (String) md.get("smartDateOptions");
  }

  public static final String sourceItemId(Map<?> md) {
    return (String) md.get("sourceItemId");
  }

  public static final String sourcePageCode(Map<?> md) {
    return (String) md.get("sourcePageCode");
  }

  public static final Double spacing(Map<?> md) {
    return (Double) md.get("spacing");
  }

  public static final Boolean sparkLine(Map<?> md) {
    return (Boolean) "Y".equals(md.get("sparkLine"));
  }

  public static final String sqlScript(Map<?> md) {
    return (String) md.get("sqlScript");
  }

  public static final Boolean stack100Percent(Map<?> md) {
    return (Boolean) "Y".equals(md.get("stack100Percent"));
  }

  public static final String startDateAttribute(Map<?> md) {
    return (String) md.get("startDateAttribute");
  }

  public static final String startTimeAttribute(Map<?> md) {
    return (String) md.get("startTimeAttribute");
  }

  public static final Double startValue(Map<?> md) {
    return (Double) md.get("startValue");
  }

  public static final String startValueCondition(Map<?> md) {
    return (String) md.get("startValueCondition");
  }

  public static final String status(Map<?> md) {
    return (String) md.get("status");
  }

  public static final Boolean stopAtEmptyRow(Map<?> md) {
    return (Boolean) "Y".equals(md.get("stopAtEmptyRow"));
  }

  /*
   * public static final ListStore<RPCModelData> store(Map<?> md) { return
   * (ListStore<RPCModelData>) md.get("store"); }
   */
  /*
   * public static final int storeExecutedCount(Map<?> md) { return (int)
   * md.get("storeExecutedCount"); }
   */
  public static final Boolean stripeRows(Map<?> md) {
    return (Boolean) "Y".equals(md.get("stripeRows"));
  }

  public static final String styleClass(Map<?> md) {
    return (String) md.get("styleClass");
  }

  public static final String sumOfViewAttribute1(Map<?> md) {
    return (String) md.get("sumOfViewAttribute1");
  }

  public static final String sumOfViewAttribute2(Map<?> md) {
    return (String) md.get("sumOfViewAttribute2");
  }

  public static final String summaryColumnColors(Map<?> md) {
    return (String) md.get("summaryColumnColors");
  }

  public static final Boolean synchronus(Map<?> md) {
    return (Boolean) "Y".equals(md.get("synchronus"));
  }

  public static final Double tabIndex(Map<?> md) {
    return (Double) md.get("tabIndex");
  }

  public static final String tabPosition(Map<?> md) {
    return (String) md.get("tabPosition");
  }

  public static final Boolean tabScroll(Map<?> md) {
    return (Boolean) "Y".equals(md.get("tabScroll"));
  }

  public static final Double tabWidth(Map<?> md) {
    return (Double) md.get("tabWidth");
  }

  public static final String targetColor(Map<?> md) {
    return (String) md.get("targetColor");
  }

  public static final String targetField(Map<?> md) {
    return (String) md.get("targetField");
  }

  public static final Double targetFillPercent(Map<?> md) {
    return (Double) md.get("targetFillPercent");
  }

  public static final String targetItemId(Map<?> md) {
    return (String) md.get("targetItemId");
  }

  public static final String targetKey(Map<?> md) {
    return (String) md.get("targetKey");
  }

  public static final Double targetThickness(Map<?> md) {
    return (Double) md.get("targetThickness");
  }

  public static final String targetValue(Map<?> md) {
    return (String) md.get("targetValue");
  }

  public static final String targetValueAttribute(Map<?> md) {
    return (String) md.get("targetValueAttribute");
  }

  public static final String taskBarColor(Map<?> md) {
    return (String) md.get("taskBarColor");
  }

  public static final Double taskBarHeight(Map<?> md) {
    return (Double) md.get("taskBarHeight");
  }

  public static final Double taskBarRoundRadius(Map<?> md) {
    return (Double) md.get("taskBarRoundRadius");
  }

  public static final String taskConnectorFromId(Map<?> md) {
    return (String) md.get("taskConnectorFromId");
  }

  public static final String taskEndDate(Map<?> md) {
    return (String) md.get("taskEndDate");
  }

  public static final String taskId(Map<?> md) {
    return (String) md.get("taskId");
  }

  public static final String taskIsConnectorStartFromId(Map<?> md) {
    return (String) md.get("taskIsConnectorStartFromId");
  }

  public static final String taskIsShowAsGroup(Map<?> md) {
    return (String) md.get("taskIsShowAsGroup");
  }

  public static final String taskLabel(Map<?> md) {
    return (String) md.get("taskLabel");
  }

  public static final String taskMilestoneDate(Map<?> md) {
    return (String) md.get("taskMilestoneDate");
  }

  public static final String taskPercentComplete(Map<?> md) {
    return (String) md.get("taskPercentComplete");
  }

  public static final String taskStartDate(Map<?> md) {
    return (String) md.get("taskStartDate");
  }

  public static final String taskToolText(Map<?> md) {
    return (String) md.get("taskToolText");
  }

  public static final String template(Map<?> md) {
    return (String) md.get("template");
  }

  public static final String templateCode(Map<?> md) {
    return (String) md.get("templateCode");
  }

  public static final String templateGoToTargets(Map<?> md) {
    return (String) md.get("templateGoToTargets");
  }

  public static final String templateItemId(Map<?> md) {
    return (String) md.get("templateItemId");
  }

  public static final String templatePageCode(Map<?> md) {
    return (String) md.get("templatePageCode");
  }

  public static final String text(Map<?> md) {
    return (String) md.get("text");
  }

  public static final String textAlignment(Map<?> md) {
    return (String) md.get("textAlignment");
  }

  public static final String textColor(Map<?> md) {
    return (String) md.get("textColor");
  }

  public static final Double thickness(Map<?> md) {
    return (Double) md.get("thickness");
  }

  /*
   * public static final ColumnConfigData this$0(Map<?> md) { return
   * (ColumnConfigData) md.get("this$0"); }
   */
  public static final Double thmBulbRadius(Map<?> md) {
    return (Double) md.get("thmBulbRadius");
  }

  public static final Double thmHeight(Map<?> md) {
    return (Double) md.get("thmHeight");
  }

  public static final Double tickMarkDecimalPrecision(Map<?> md) {
    return (Double) md.get("tickMarkDecimalPrecision");
  }

  public static final String timeEndValue(Map<?> md) {
    return (String) md.get("timeEndValue");
  }

  public static final String timeFormat(Map<?> md) {
    return (String) md.get("timeFormat");
  }

  public static final Double timeIncrement(Map<?> md) {
    return (Double) md.get("timeIncrement");
  }

  public static final String timeStartValue(Map<?> md) {
    return (String) md.get("timeStartValue");
  }

  public static final String title(Map<?> md) {
    return (String) md.get("title");
  }

  public static final Boolean dragging(Map<?> md) {
    return "Y".equals(md.get("dragging"));
  }

  public static final String titleAttribute(Map<?> md) {
    return (String) md.get("titleAttribute");
  }

  public static final Boolean titleCollapse(Map<?> md) {
    return (Boolean) "Y".equals(md.get("titleCollapse"));
  }

  /*
   * public static final Object toValue(Map<?> md) { return (Object)
   * md.get("toValue"); }
   */
  public static final String toolTip(Map<?> md) {
    return (String) md.get("toolTip");
  }

  /*
   * public static final int totalPageComponets(Map<?> md) { return (int)
   * md.get("totalPageComponets"); }
   */
  public static final Boolean trackMouseOver(Map<?> md) {
    return (Boolean) "Y".equals(md.get("trackMouseOver"));
  }

  public static final Boolean transientDataSource(Map<?> md) {
    return (Boolean) "Y".equals(md.get("transientDataSource"));
  }

  public static final Boolean transientMetaData(Map<?> md) {
    return (Boolean) "Y".equals(md.get("transientMetaData"));
  }

  public static final String treeChildViewAttribute(Map<?> md) {
    return (String) md.get("treeChildViewAttribute");
  }

  public static final String treeIconViewAttribute(Map<?> md) {
    return (String) md.get("treeIconViewAttribute");
  }

  public static final String treeIsLeafViewAttribute(Map<?> md) {
    return (String) md.get("treeIsLeafViewAttribute");
  }

  public static final String treeParentViewAttribute(Map<?> md) {
    return (String) md.get("treeParentViewAttribute");
  }

  public static final Boolean trendZone(Map<?> md) {
    return (Boolean) "Y".equals(md.get("trendZone"));
  }

  public static final String type(Map<?> md) {
    return (String) md.get("type");
  }

  public static final Boolean typeAhead(Map<?> md) {
    return (Boolean) "Y".equals(md.get("typeAhead"));
  }

  public static final String uiItemId(Map<?> md) {
    return (String) md.get("uiItemId");
  }

  /*
   * public static final List<DBItemData> uiItems(Map<?> md) { return
   * (List<DBItemData>) md.get("uiItems"); }
   */
  public static final String uncheckedValue(Map<?> md) {
    return (String) md.get("uncheckedValue");
  }

  public static final String unlockNotify(Map<?> md) {
    return (String) md.get("unlockNotify");
  }

  public static final Boolean updateAllowed(Map<?> md) {
    return (Boolean) "Y".equals(md.get("updateAllowed"));
  }

  public static final Double uploadLimit(Map<?> md) {
    return (Double) md.get("uploadLimit");
  }

  public static final Double upperLimit(Map<?> md) {
    return (Double) md.get("upperLimit");
  }

  public static final String url(Map<?> md) {
    return (String) md.get("url");
  }

  public static final String urlName(Map<?> md) {
    return (String) md.get("urlName");
  }

  public static final Boolean useColorNameAsValue(Map<?> md) {
    return (Boolean) "Y".equals(md.get("useColorNameAsValue"));
  }

  public static final Boolean useMarker(Map<?> md) {
    return (Boolean) "Y".equals(md.get("useMarker"));
  }

  public static final Boolean useSameSlantAngle(Map<?> md) {
    return (Boolean) "Y".equals(md.get("useSameSlantAngle"));
  }

  /*
   * public static final UserAccess userAccess(Map<?> md) { return (UserAccess)
   * md.get("userAccess"); }
   */
  public static final String userIdAttribute(Map<?> md) {
    return (String) md.get("userIdAttribute");
  }

  public static final Boolean validateBeforeRecordCreate(Map<?> md) {
    return (Boolean) "Y".equals(md.get("validateBeforeRecordCreate"));
  }

  public static final Boolean validateOnBlur(Map<?> md) {
    return (Boolean) "Y".equals(md.get("validateOnBlur"));
  }

  public static final String validator(Map<?> md) {
    return (String) md.get("validator");
  }

  public static final String valueAttribute(Map<?> md) {
    return (String) md.get("valueAttribute");
  }

  public static final Boolean valueInside(Map<?> md) {
    return (Boolean) "Y".equals(md.get("valueInside"));
  }

  public static final Boolean valueOnRight(Map<?> md) {
    return (Boolean) "Y".equals(md.get("valueOnRight"));
  }

  public static final String variable(Map<?> md) {
    return (String) md.get("variable");
  }

  public static final Double versionId(Map<?> md) {
    return (Double) md.get("versionId");
  }

  public static final Boolean verticalGraph(Map<?> md) {
    return (Boolean) "Y".equals(md.get("verticalGraph"));
  }

  public static final String viewAttribute(Map<?> md) {
    return (String) md.get("viewAttribute");
  }

  public static final Boolean visible(Map<?> md) {
    return (Boolean) !"N".equals(md.get("visible"));
  }

  public static final String visibleCondition(Map<?> md) {
    return (String) md.get("visibleCondition");
  }

  public static final String widgetType(Map<?> md) {
    return (String) md.get("widgetType");
  }

  public static final String width(Map<?> md) {
    return (String) md.get("width");
  }

  public static final String wildCardAttribute(Map<?> md) {
    return (String) md.get("wildCardAttribute");
  }

  public static final String windowTitle(Map<?> md) {
    return (String) md.get("windowTitle");
  }

  public static final Boolean wrapColumnHeader(Map<?> md) {
    return (Boolean) "Y".equals(md.get("wrapColumnHeader"));
  }

  public static final String xAxisLabel(Map<?> md) {
    return (String) md.get("xAxisLabel");
  }

  public static final String xAxisValueAttribute(Map<?> md) {
    return (String) md.get("xAxisValueAttribute");
  }

  /*
   * public static final Object xtemplate(Map<?> md) { return (Object)
   * md.get("xtemplate"); }
   */
  public static final String yAxisLabel(Map<?> md) {
    return (String) md.get("yAxisLabel");
  }

  public static final String yAxisValueAttribute(Map<?> md) {
    return (String) md.get("yAxisValueAttribute");
  }

  public static final String zAxisValueAttribute(Map<?> md) {
    return (String) md.get("zAxisValueAttribute");
  }

  public static final Double zoomLevel(Map<?> md) {
    return (Double) md.get("zoomLevel");
  }

}
