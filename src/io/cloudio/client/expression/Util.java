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

public class Util {

  public static boolean isBoolean(String st) {
    st = st.toUpperCase();
    if ("TRUE".equals(st) || "FALSE".equals(st)) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Is the string a constant?
   * 
   * @param st
   *          The string.
   * @return <code>true</code>, if the input string is a number.
   */
  public static boolean isConstant(String st) {
    if (st.charAt(0) == '\'' && st.charAt(st.length() - 1) == '\'') {
      return true;
    } else {
      return false;
    }
  }

  public static boolean isHashVariable(String st) {
    if (st.charAt(0) == '#' && st.charAt(st.length() - 1) == '}' && st.charAt(1) == '{') {
      return true;
    } else {
      return false;
    }
  }

  public static String stripQuotes(String st) {
    if (st != null && !"".equals(st) && isConstant(st)) {
      return st.substring(1, st.length() - 1);
    } else {
      return st;
    }
  }

  public static boolean getBooleanValue(Object obj) {
    if (obj instanceof Boolean) {
      return (Boolean) obj;
    }
    return false;
  }

  public static String getStringValue(Object obj) {
    if (obj == null) {
      // return empty string as the expression 'PO# ' + #{}
      // is showing as PO# null
      return "";
    } else if (obj instanceof String) {
      return stripQuotes((String) obj);
    } else {
      return obj.toString();
    }
  }

  /**
   * What character to use for decimal separators.
   */
  private static final char decimalSeparator = '.';

  /**
   * What character to use for minus sign (negative values).
   */
  private static final char minusSign = '-';

  /**
   * Is the string a number?
   * 
   * @param st
   *          The string.
   * @return <code>true</code>, if the input string is a number.
   */
  public static boolean isNumber(String st) {
    if (st.charAt(0) == minusSign && st.length() == 1)
      return false;
    for (char ch : st.toCharArray()) {
      if (!Character.isDigit(ch) && ch != minusSign && ch != decimalSeparator)
        return false;
    }
    return true;
  }

  public static boolean equals(Object v1, Object v2) {
    if (v1 == v2) {
      return true;
    } else if (v1 == null || v2 == null) {
      return false;
    } else {
      return v1.equals(v2);
    }
  };

  public static String toCamelCase(String str) {
    if (str == null || str.length() == 0) {
      return str;
    }

    StringBuilder result = new StringBuilder();

    /*
     * Pretend space before first character
     */
    char prevChar = '0';

    /*
     * Change underscore to space, insert space before capitals
     */
    for (int i = 0; i < str.length(); i++) {
      char c = str.charAt(i);
      if ((c == ' ' || c == '_')) {
        // ignore
      } else if (prevChar == ' ' || prevChar == '_') {
        result.append(Character.toUpperCase(c));
      } else {
        result.append(Character.toLowerCase(c));
      }
      prevChar = c;
    }

    return result.toString();
  }
}
