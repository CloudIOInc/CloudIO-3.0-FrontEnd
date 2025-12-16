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

package io.cloudio.client.data;

import gwt.interop.utils.client.collections.JsArray;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.Array;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.expression.ExpressionContext;
import io.cloudio.client.expression.ExpressionEngine;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.utils.StringUtil;

public class Util {

  public static String parseWhereClause(String where, Array<Object> params, AbstractDataStore source,
          PlatformContext platformContext, Record record) throws Exception {
    if (where != null) {
      int idx = -1;
      idx = where.indexOf("#{");
      String fullBlkName;
      Object value = null;
      while (idx >= 0) {
        int toidx = -1;

        toidx = where.indexOf("}", idx);
        if (toidx == -1) {
          throw new Exception("No matching } found for #{ at index [" + idx + "]");
        }

        fullBlkName = where.substring(idx + 2, toidx);
        value = ExpressionContext.resolveVariable(fullBlkName, platformContext, record, null);
        where = StringUtil.replace(where, "#{" + fullBlkName + "}", "?");
        params.push(value);
        idx = where.indexOf("#{");
      }
    }
    return where;
  }

  public static Array<String> extractAliasesFromExpression(String expression, String defaultDataSourceAlias,
          PlatformContext platformContext) {
    Array<String> array = JsArray.create();
    if (expression != null) {
      int idx = expression.indexOf("#{");
      if (idx == -1 && ExpressionEngine.isTemplateLiterals(expression)) {
        idx = expression.indexOf("${");
      }
      String blkName, fullBlkName;
      int toidx = -1;
      int dotIdx = -1;
      while (idx >= 0) {
        toidx = expression.indexOf("}", idx);
        if (toidx == -1) {
          Platform.get().showError("Developer Issue", "No matching } found for #{ at index "
                  + idx + " in expression [" + expression + "]");
          return array;
        }
        fullBlkName = expression.substring(idx + 2, toidx).trim();
        dotIdx = fullBlkName.indexOf('.');
        blkName = null;
        if (dotIdx != -1) {
          blkName = fullBlkName.substring(0, dotIdx).trim();
        }
        String blkNameLC = null;
        if (blkName != null) {
          blkNameLC = blkName.toLowerCase();
        }
        if (blkName == null || "session".equals(blkNameLC) || "global".equals(blkNameLC) || "profile".equals(blkNameLC)
                || "params".equals(blkNameLC) || "screen".equals(blkNameLC) || "this".equals(blkNameLC)
                || "page".equals(blkNameLC) || "$page".equals(blkNameLC) || "cache".equals(blkNameLC)
                || "props".equals(blkNameLC)) {
          // skip
        } else if ("transaction".equals(blkNameLC)) {
          String _temp = fullBlkName.substring(dotIdx + 1, toidx);
          int ind = _temp.indexOf('.');
          if (ind == -1) {
            Platform.get().showError("Developer Issue",
                    "Missing property of transaction in expression [" + expression + "]");
            return array;
          }
          String transactionCode = _temp.substring(0, ind);
          if (transactionCode.trim().length() > 0) {
            List<String> list = platformContext.getTransactionDataSources(transactionCode);
            list.forEach((dataSource, b) -> {
              AbstractDataStore ss = platformContext.getDataStore(dataSource.trim(), null);
              if (ss != null) {
                if (array.indexOf(dataSource.trim()) == -1) {
                  array.push(dataSource.trim());
                }
              }
              return true;
            });
          } else {
            Platform.get().showError("Developer Issue", "Transaction Code missing in [" + blkName + "] found at index "
                    + idx + " in expression [" + expression + "]");
          }
        } else {
          AbstractStoreIface ss = platformContext.getDataStore(blkName.trim(), null);
          if (ss == null) {
            ss = platformContext.getJSONStore(blkName.trim());
          }
          if (ss != null) {
            if (array.indexOf(blkName.trim()) == -1) {
              array.push(blkName.trim());
            }
          } else {
            Platform.get().showError("Developer Issue", "Invalid datasource alias [" + blkName + "] found at index "
                    + idx + " in expression [" + expression + "]");
          }
        }
        idx = expression.indexOf("#{", toidx);
      }
    }
    return array;
  }

  public final static boolean isAbortError(Object reason) {
    return "AbortError".equals(JsHelper.getObjectProperty(reason, "name"));
  }

  private static Integer compareStringDate(String value1, String value2) {
    if (value1 != null && value2 != null) {
      Double diff = IOReactAPI.getIO().dateDiff(value1, value2, "second");
      if (diff > 0) {
        return 1;
      }
      if (diff < 0) {
        return -1;
      }
      return 0;
    } else if (value1 == null) {
      return 1;
    } else if (value2 == null) {
      return -1;
    } else {
      return 0;
    }
  }

  private static Integer compareDouble(Double value1, Double value2) {
    if (value1 != null && value2 != null) {
      return value1.compareTo(value2);
    } else if (value1 == null) {
      return 1;
    } else if (value2 == null) {
      return -1;
    } else {
      return 0;
    }
  }

  private static Integer compareString(String value1, String value2) {
    if (value1 != null && value2 != null) {
      return value1.toLowerCase().compareTo(value2.toLowerCase());
    } else if (value1 == null) {
      return 1;
    } else if (value2 == null) {
      return -1;
    } else {
      return 0;
    }
  }

  public final static List<Record> sortLocalRecords(List<Record> records, String column, String order,
          String itemType) {
    List<Record> sortedRecords = records.sort((r1, r2) -> {
      switch (itemType) {
      case "io.IOGridNumberColumn": {
        Double val1 = r1.getDouble(column);
        Double val2 = r2.getDouble(column);
        return compareDouble(val1, val2);
      }
      case "io.CardTable": {
        Double val1 = r1.getDouble(column);
        Double val2 = r2.getDouble(column);
        return compareDouble(val1, val2);
      }
      case "io.IOGridStringColumn":
      case "io.IOGridSelectColumn":
      case "io.IOGridLOVColumn":
      case "io.IOGridCheckboxColumn": {
        String val1 = r1.getString(column);
        String val2 = r2.getString(column);
        return compareString(val1, val2);
      }
      case "io.IOGridDateColumn": {
        String val1 = r1.getString(column);
        String val2 = r2.getString(column);
        return compareStringDate(val2, val1);
      }
      }
      return 0;
    });
    return "ASC".equals(order.toUpperCase()) ? sortedRecords : sortedRecords.reverse();
  }

}
