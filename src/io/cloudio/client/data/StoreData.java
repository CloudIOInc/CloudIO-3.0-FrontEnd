
package io.cloudio.client.data;

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class StoreData {
  static final Array<StringMap<Object>> EMPTY_DATA = JsArray.create();
  public static final List<Record> EMPTY_RECORDS = Immutable.List();
  public Array<StringMap<Object>> data = EMPTY_DATA;
  public List<Record> deletedRecords = EMPTY_RECORDS;
  public List<Record> orignialRecords = EMPTY_RECORDS;
  protected Array<StringMap<Object>> ioSearchFilterConfigs;
  public List<Record> records = EMPTY_RECORDS;
  protected String remoteQuickFilter = null;
  public RestAPIRequest request;
  public String sortColumn;
  public String sortOrder;

  public Double totalLength = 0.0;
  protected Record lastQueriedTransactionParentRecord;
  // Need to check below variables.

  public boolean paged = true;
  protected boolean paginationPending = false;
  public boolean hasMore = false;
}
