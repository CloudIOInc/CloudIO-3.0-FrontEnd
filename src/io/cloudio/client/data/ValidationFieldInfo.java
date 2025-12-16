package io.cloudio.client.data;

import gwt.interop.utils.shared.collections.StringMap;

public class ValidationFieldInfo {

  String itemId;
  String pageState;
  StringMap<Object> params;
  String fieldLabel;
  private String viewAttribute;
  
  public String getItemId() {
    return itemId;
  }
  public void setItemId(String itemId) {
    this.itemId = itemId;
  }
  public String getPageState() {
    return pageState;
  }
  public void setPageState(String pageState) {
    this.pageState = pageState;
  }
  public StringMap<Object> getParams() {
    return params;
  }
  public void setParams(StringMap<Object> params) {
    this.params = params;
  }
  public String getFieldLabel() {
    return fieldLabel;
  }
  public void setFieldLabel(String fieldLabel) {
    this.fieldLabel = fieldLabel;
  }
  public String getViewAttribute() {
    return viewAttribute;
  }
  public void setViewAttribute(String viewAttribute) {
    this.viewAttribute = viewAttribute;
  }
   
}
