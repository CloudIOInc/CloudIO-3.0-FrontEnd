
package io.cloudio.client.data;

import io.cloudio.client.immutablejs.List;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class SaveStatus {
  public int deleteCount = 0, insertCount = 0, updateCount = 0, validateCount = 0;
  public List<Record> savedRecords;
  public List<Record> insertedRecords;
  public List<Record> updatedRecords;
  public List<Record> deletedRecords;
  public List<Record> validatedRecords;

  protected SaveStatus() {

  }
}
