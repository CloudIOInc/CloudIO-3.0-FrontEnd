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

package io.cloudio.client.expression;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import com.google.gwt.core.client.GWT;

import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.collections.Array;
import gwt.interop.utils.shared.collections.StringMap;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.Record;
import io.cloudio.client.expression.functions.ClientFormatDate;
import io.cloudio.client.expression.functions.ClientFormatPrettyDate;
import io.cloudio.client.expression.functions.ClientLog;
import io.cloudio.client.expression.functions.ClientSideFormat;
import io.cloudio.client.expression.functions.ClientToDate;
import io.cloudio.client.expression.functions.ClientTranslate;
import io.cloudio.client.expression.functions.DecodeFunction;
import io.cloudio.client.expression.functions.EvalXFunction;
import io.cloudio.client.expression.functions.IfFunction;
import io.cloudio.client.expression.functions.NotFunction;
import io.cloudio.client.expression.functions.NvlFunction;
import io.cloudio.client.expression.functions.Sysdate;
import io.cloudio.client.expression.functions.ToNumber;
import io.cloudio.client.expression.functions.UserInfo;
import io.cloudio.client.expression.functions.VarFunction;
import io.cloudio.client.future.Deferred;
import io.cloudio.client.future.Promise;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.Platform;

public class Functions {
  private static final String ENTRIES = "entries";
  private static final String VALUE = "value";
  private static final String DATA = "data";
  private static final String ATTRIBUTE = "attribute";
  static String currentCategory = "Others";

  private static Function<?, ?> addFunction(Function<?, ?> function) {
    function.setCategory(currentCategory);
    return ExpressionEngine.addFunction(function);
  }

  private static Object getEntries(
          JsPlainObj entry, String attribute) {
    Object finalValue = null;
    if (entry instanceof JsPlainObj) {
      if (entry.hasKey("type") && entry.hasKey(ENTRIES)) {
        Array<Object> nestedEntries = entry.getObj(ENTRIES);
        if (nestedEntries != null) {
          for (int i1 = 0; i1 < nestedEntries.getLength(); i1++) {
            JsPlainObj nestedEntry = (JsPlainObj) nestedEntries.get(i1);
            finalValue = getEntries(nestedEntry, attribute);
            if (finalValue != null) {
              return finalValue;
            }
          }
        }
      } else {
        if (entry.hasKey(ATTRIBUTE) && entry.hasKey(DATA)) {
          String attributeName = entry.getStr(ATTRIBUTE);
          if (attributeName.equals(attribute)) {
            JsPlainObj data = entry.getObj(DATA);
            if (data != null && data.hasKey(VALUE)) {
              return data.getObj(VALUE);
            }
          }
        }
      }
    }
    return null;
  }

  private static void addSmartSearchFunctions() {
    currentCategory = "SmartSearch";
    addFunction(new Function<Object, Object>("getSmartSearchValue", 2, 2) {
      @Override
      public Object eval(List<Object> parameters, IContext context) {
        String smartSearchId = (String) parameters.get(0);
        String attribute = (String) parameters.get(1);
        Object value = null;
        Map<Object> itemData = Platform.get().current().item(smartSearchId);
        if (itemData != null && attribute != null) {
          io.cloudio.client.immutablejs.List<Object> entries = itemData.get("$entries");
          if (entries != null) {
            for (int i = 0; i < entries.size; i++) {
              JsPlainObj entry = (JsPlainObj) entries.get(i);
              if (entry instanceof JsPlainObj) {
                value = getEntries(entry, attribute);
                if (value != null) {
                  return value;
                }
              }
            }
          }
        }
        return null;
      }
    });
  }

  private static void addMathFunctions() {
    currentCategory = "Number";
    addFunction(new Function<Object, Double>("random", 0, 0) {
      @Override
      public Double eval(List<Object> parameters, IContext context) {
        return Math.random();
      }
    });
    addFunction(new Function<Double, Double>("sin", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.sin(Math.toRadians(parameters.get(0).doubleValue()));
      }
    });
    addFunction(new Function<Double, Double>("cos", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.cos(Math.toRadians(parameters.get(0).doubleValue()));
      }
    });
    addFunction(new Function<Double, Double>("tan", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.tan(Math.toRadians(parameters.get(0).doubleValue()));
      }
    });
    addFunction(new Function<Double, Double>("sinh", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.sinh(parameters.get(0).doubleValue());
      }
    });
    addFunction(new Function<Double, Double>("cosh", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.cosh(parameters.get(0).doubleValue());
      }
    });
    addFunction(new Function<Double, Double>("tanh", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.tanh(parameters.get(0).doubleValue());
      }
    });
    addFunction(new Function<Double, Double>("rad", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.toRadians(parameters.get(0).doubleValue());
      }
    });
    addFunction(new Function<Double, Double>("deg", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.toDegrees(parameters.get(0).doubleValue());
      }
    });
    addFunction(new Function<Double, Double>("max", 2, 20) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        parameters.sort(new Comparator<Double>() {
          @Override
          public int compare(Double o1, Double o2) {
            return o2.compareTo(o1);
          }
        });
        return parameters.get(0);
      }
    });
    addFunction(new Function<Double, Double>("min", 2, 20) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        parameters.sort(new Comparator<Double>() {
          @Override
          public int compare(Double o1, Double o2) {
            return o1.compareTo(o2);
          }
        });
        return parameters.get(0);
      }
    });
    addFunction(new Function<Double, Double>("abs", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.abs(parameters.get(0));
      }
    });
    addFunction(new Function<Double, Double>("log", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.log(parameters.get(0).doubleValue());

      }
    });
    addFunction(new Function<Double, Double>("log10", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.log10(parameters.get(0).doubleValue());

      }
    });
    addFunction(new Function<Double, Double>("round", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return (double) Math.round(parameters.get(0));
      }
    });
    addFunction(new Function<Double, Double>("floor", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.floor(parameters.get(0));
      }
    });
    addFunction(new Function<Double, Double>("ceil", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.ceil(parameters.get(0));
      }
    });
    addFunction(new Function<Double, Double>("sqrt", 1, 1) {
      @Override
      public Double eval(List<Double> parameters, IContext context) {
        return Math.sqrt(parameters.get(0));
      }
    });
  }

  private static void addStringFunctions() {
    currentCategory = "String";
    addFunction(new Function<String, Boolean>("match", 2, 2) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        String regex = parameters.get(1);
        if (value == null || regex == null) {
          return false;
        }
        return value.matches(regex);
      }
    });
    addFunction(new Function<Object, String>("concat", 2, 20) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        StringBuilder sb = new StringBuilder();
        int len = parameters.size();
        for (int i = 0; i < len; i++) {
          sb.append(Util.getStringValue(parameters.get(i)));
        }
        return sb.toString();
      }
    });
    // addFunction(new Function<Object, Promise>("CONCATP", 2, 20) {
    // @Override
    // public Promise eval(List<Object> parameters, IContext context) {
    // Deferred dfd = new Deferred();
    // // dfd.resolve(parameters.get(0));
    //
    // StringBuilder sb = new StringBuilder();
    // int len = parameters.size();
    // for (int i = 0; i < len; i++) {
    // sb.append(Util.getStringValue(parameters.get(i)));
    // }
    // dfd.resolve(sb.toString());
    //
    // return dfd.promise();
    // }
    // });
    addFunction(new Function<Object, String>("charAt", 2, 2) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        return ((String) parameters.get(0)).charAt(((Double) parameters.get(1)).intValue()) + "";
      }
    });
    // addFunction(new Function<Object, Promise>("CHARATP", 2, 2) {
    // @Override
    // public Promise eval(List<Object> parameters, IContext context) {
    // Deferred dfd = new Deferred();
    // // dfd.resolve(parameters.get(0));
    //
    // char c = ((String) parameters.get(0)).charAt(((Double)
    // parameters.get(1)).intValue());
    // dfd.resolve(c);
    //
    // return dfd.promise();
    // }
    // });
    addFunction(new Function<String, Boolean>("contains", 2, 2) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        String match = parameters.get(1);
        if (value == null || match == null) {
          return false;
        }
        return value.contains(match);
      }
    });
    addFunction(new Function<String, Boolean>("containsIgnoreCase", 2, 2) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        String match = parameters.get(1);
        if (value == null || match == null) {
          return false;
        }
        return value.toLowerCase().contains(match.toLowerCase());
      }
    });
    addFunction(new Function<String, Boolean>("endsWith", 2, 2) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        String match = parameters.get(1);
        if (value == null || match == null) {
          return false;
        }
        return value.endsWith(match);
      }
    });
    addFunction(new Function<String, Double>("indexOf", 2, 2) {
      @Override
      public Double eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) {
          return -1d;
        }
        return Double.valueOf(value.indexOf((parameters.get(1))));
      }
    });
    addFunction(new Function<String, Double>("lastIndexOf", 2, 2) {
      @Override
      public Double eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) {
          return -1d;
        }
        return Double.valueOf(value.lastIndexOf((parameters.get(1))));
      }
    });
    addFunction(new Function<String, Boolean>("startsWith", 2, 2) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        String match = parameters.get(1);
        if (value == null || match == null) {
          return false;
        }
        return value.startsWith(match);
      }
    });
    addFunction(new Function<Object, String>("substr", 2, 3) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        if (parameters.get(0) == null || parameters.get(1) == null) {
          return null;
        }
        String value = (String) parameters.get(0);
        int fromIndex = ((Number) parameters.get(1)).intValue();
        if (fromIndex < 0 || fromIndex >= value.length()) {
          return null;
        }
        if (parameters.size() == 2) {
          return value.substring(fromIndex);
        } else if (parameters.get(2) instanceof Number) {
          return value.substring(fromIndex, ((Number) parameters.get(2)).intValue());
        }
        throw new ExpressionException(
                "Invalid parameters passed to substr " + Arrays.toString(parameters.toArray()));
      }
    });
    addFunction(new Function<String, String>("replace", 3, 3) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) return null;
        return value.replace(parameters.get(1), parameters.get(2));
      }
    });
    addFunction(new Function<String, String>("replaceAll", 3, 3) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) return null;
        return value.replaceAll(parameters.get(1), parameters.get(2));
      }
    });
    addFunction(new Function<String, String>("replaceFirst", 3, 3) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) return null;
        return value.replaceFirst(parameters.get(1), parameters.get(2));
      }
    });
    addFunction(new Function<String, String>("trim", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : parameters.get(0).trim();
      }
    });
    addFunction(new Function<String, String>("toUpperCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : parameters.get(0).toUpperCase();
      }
    });
    addFunction(new Function<String, String>("toLowerCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : parameters.get(0).toLowerCase();
      }
    });
    addFunction(new Function<String, Double>("length", 1, 1) {
      @Override
      public Double eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? 0d : Double.valueOf(parameters.get(0).length());
      }
    });
    addFunction(new Function<String, Boolean>("anyOf", 3, 200) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        int len = parameters.size();
        for (int i = 1; i < len; i++) {
          String match = parameters.get(i);
          if (Util.equals(value, match)) {
            return true;
          }
        }
        return false;
      }
    });
  }

  private static void addClientFunctions() {
    currentCategory = "Screen";
    addFunction(new NoParamFunction<Boolean>("isExtraSmallScreen") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isExtraLargeScreen();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isSmallScreen") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isSmallScreen();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isMediumScreen") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isMediumScreen();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isLargeScreen") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isLargeScreen();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isExtraLargeScreen") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isExtraLargeScreen();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isSmallScreenUp") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isSmallScreenUp();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isMediumScreenUp") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isMediumScreenUp();
      }
    });
    addFunction(new NoParamFunction<Boolean>("isLargeScreenUp") {
      @Override
      public Boolean eval(IContext context) {
        return IOReactAPI.getIO().isLargeScreenUp();
      }
    });
    currentCategory = "Log";
    addFunction(new ClientLog("debug"));
    currentCategory = "Number";
    addFunction(new ClientSideFormat());
    currentCategory = "User";
    addFunction(new UserInfo());
    currentCategory = "Other";
    addFunction(new ClientTranslate());
    addFunction(new Function<Object, Promise>("promise", 1, 1) {
      @Override
      public Promise eval(List<Object> parameters, IContext context) {
        Deferred dfd = new Deferred();
        dfd.resolve(parameters.get(0));
        return dfd.promise();
      }
    });
    currentCategory = "String";
    addFunction(new Function<String, String>("_startCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null
                : IOReactAPI.getIO().lodash().startCase(parameters.get(0));
      }
    });
    addFunction(new Function<String, String>("_camelCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null
                : IOReactAPI.getIO().lodash().camelCase(parameters.get(0));
      }
    });
    addFunction(new Function<String, String>("_kebabCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : IOReactAPI.getIO().lodash().kebabCase(parameters.get(0));
      }
    });
    addFunction(new Function<String, String>("_lowerCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : IOReactAPI.getIO().lodash().lowerCase(parameters.get(0));
      }
    });
    addFunction(new Function<String, String>("_snakeCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : IOReactAPI.getIO().lodash().snakeCase(parameters.get(0));
      }
    });
    addFunction(new Function<String, String>("_upperCase", 1, 1) {
      @Override
      public String eval(List<String> parameters, IContext context) {
        return parameters.get(0) == null ? null : IOReactAPI.getIO().lodash().upperCase(parameters.get(0));
      }
    });
    currentCategory = "User";
    addFunction(new Function<String, Boolean>("hasRole", 1, 1) {
      @Override
      public Boolean eval(List<String> parameters, IContext context) {
        String value = parameters.get(0);
        if (value == null) {
          return false;
        }
        return Platform.get().hasRole(value);
      }
    });
  }

  private static void addClientDateFunctions() {
    currentCategory = "Date";
    addFunction(new Sysdate());
    addFunction(new Function<Object, String>("dateAdd", 2, 3) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        Object date = parameters.get(0);
        Object diff = parameters.get(1);
        if (!isEmpty(date) && !isEmpty(diff)) {
          try {
              return context.addDate(date, diff,
                    parameters.size() > 2 ? parameters.get(2).toString() : null);

          } catch (Throwable t) {
            throw new ExpressionException(t.getMessage());
          }
        } else {
          throw new ExpressionException("No parameters passed to dateAdd function!");
        }
      }
    });
    addFunction(new Function<String, Double>("dateDiff", 2, 3) {
      @Override
      public Double eval(List<String> parameters, IContext context) {
        Object from = parameters.get(0);
        Object to = parameters.get(1);
        if (!isEmpty(from) && !isEmpty(to)) {
          try {
              return context.diffDate(parameters.get(0), parameters.get(1),
                    parameters.size() > 2 ? parameters.get(2).toString() : null);

          } catch (Throwable t) {
            throw new ExpressionException(t.getMessage());
          }
        } else {
          throw new ExpressionException("No parameters passed to dateDiff function!");
        }
      }
    });
    addFunction(new ClientFormatDate());
    addFunction(new ClientFormatPrettyDate());
    addFunction(new ClientToDate());
  }

  private static void addRecordFunctions() {
    currentCategory = "Record";
    addFunction(new Function<Object, String>("recordStatus", 1, 2) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        Object param1 = parameters.get(0);
        if (param1 != null) {
          if (param1 instanceof Record) {
            return ((Record) param1).getStatus();
          } else if (param1 instanceof String) {
            String dsName = parameters.get(0).toString();
            if (dsName != null) {
              AbstractDataStore store = Platform.get().current().getDataStore(dsName, null);
              if (store != null) {
                if (store.size() > 0) {
                  if (parameters.size() == 2) {
                    Double rownum = (Double) parameters.get(1);
                    if (rownum < 0 || rownum >= store.size()) {
                      throw new ExpressionException(
                              "Rownum value [" + rownum + "] exceeds maximum record size or an invalid number");
                    }
                    return store.getRecordAt(rownum).getStatus();
                  } else {
                    return store.getCurrentRecord().getStatus();
                  }
                }
              } else {
                throw new ExpressionException("No datasource found with the alias name " + dsName);
              }

            }
            return null;
          }
        }
        return null;
      }
    });
    addFunction(new Function<Object, Boolean>("recordHasErrors", 1, 1) {
      @Override
      public Boolean eval(List<Object> parameters, IContext context) {
        Object record = parameters.get(0);
        if (record != null) {
          if (!(record instanceof Record)) {
            throw new ExpressionException("First parameter of recordHasErrors must be a Record!");
          }
          return ((Record) record).hasErrors();
        }
        return false;
      }
    });
    addFunction(new Function<Object, String>("recordAttributeError", 2, 2) {
      @Override
      public String eval(List<Object> parameters, IContext context) {
        Object record = parameters.get(0);
        if (record != null) {
          if (!(record instanceof Record)) {
            throw new ExpressionException("First parameter of recordAttributeError must be a Record!");
          }
          String attributeCode = (String) parameters.get(1);
          if (attributeCode == null) {
            throw new ExpressionException("Second parameter of recordAttributeError should not be null!");
          }
          return ((Record) record).getError(attributeCode);
        }
        return null;
      }
    });
    addFunction(new Function<Object, Double>("recordErrorsSize", 1, 1) {
      @Override
      public Double eval(List<Object> parameters, IContext context) {
        Object record = parameters.get(0);
        if (record != null) {
          if (!(record instanceof Record)) {
            throw new ExpressionException("First parameter of recordErrorsSize must be a Record!");
          }
          StringMap<String> errors = ((Record) record).getErrors();
          if (errors != null) {
            return (double) errors.keys().getLength();
          }
        }
        return 0d;
      }
    });
  }

  private static void addOtherFunctions() {
    currentCategory = "Other";
    addFunction(new NotFunction());
    addFunction(new IfFunction());
    addFunction(new NvlFunction("ifNull"));
    addFunction(new NvlFunction("nvl"));
    addFunction(new DecodeFunction());
    addFunction(new ToNumber());
    addFunction(new VarFunction());
    addFunction(new EvalXFunction());
    addFunction(new Function<String, Object>("getItemProperty", 2, 2) {
      @Override
      public Object eval(List<String> parameters, IContext context) {
        String itemId = parameters.get(0);
        String property = parameters.get(1);
        Map<Object> itemData = Platform.get().current().getMetadataById(itemId);
        if (itemData != null && property != null) {
          return itemData.get(property);
        }
        return null;
      }
    });
    addFunction(new Function<String, Double>("getChildrenSize", 1, 2) {
      @Override
      public Double eval(List<String> parameters, IContext context) {
        String itemId = parameters.get(0);
        boolean visibleOnly = parameters.size() > 1 ? "Y".equals(parameters.get(1)) : false;
        return Platform.get().current().getChildrenSize(itemId, visibleOnly);
      }
    });
    addFunction(new Function<String, Object>("nullVal", 0, 0) {
      @Override
      public Object eval(List<String> parameters, IContext context) {
        return null;
      }
    });

  }

  private static void initCommon() {
    addStringFunctions();
    addMathFunctions();
    addSmartSearchFunctions();
    addOtherFunctions();
    addClientDateFunctions();
  }

  public static void initServer() {
    initCommon();
  }

  public static void initClient() {
    initCommon();
    if (GWT.isClient()) {
      addClientFunctions();
      addRecordFunctions();
    }
  }

  public static boolean isEmpty(Object value) {
    if (value == null) {
      return true;
    }
    return value.toString().isEmpty();
  }
}
