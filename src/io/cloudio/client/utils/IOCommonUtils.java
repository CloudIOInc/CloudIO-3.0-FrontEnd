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

package io.cloudio.client.utils;

import java.util.Date;

import com.google.gwt.i18n.client.DateTimeFormat;

import gwt.interop.utils.shared.collections.Array;

public class IOCommonUtils {
  static final String SPACE = " ";

  public static String getPrettyDate(Date date, DateTimeFormat format) {
    if (date == null) {
      return null;
    }
    long current = new Date().getTime(), timestamp = date.getTime(), diff = (current - timestamp) / 1000;
    int amount = 0;
    String what = "";
    boolean isLater = false;
    if (diff < 0) {
      isLater = true;
      diff = -diff;
      // return date.toString();
    }

    /**
     * Second counts 3600: hour 86400: day 604800: week 2592000: month 31536000:
     * year
     */

    // if(diff > 31536000) {
    // amount = (int)(diff/31536000);
    // what = "year";
    // }
    // if date is 2 months ago, it displays the date.
    if (diff > 2 * 2592000) {
      return format.format(date);
    } else if (diff > 2592000) {
      amount = (int) (diff / 2592000);
      what = "month";
    } else if (diff > 604800) {
      amount = (int) (diff / 604800);
      what = "week";
    } else if (diff > 86400) {
      amount = (int) (diff / 86400);
      what = "day";
    } else if (diff > 3600) {
      amount = (int) (diff / 3600);
      what = "hour";
    } else if (diff > 60) {
      amount = (int) (diff / 60);
      what = "minute";
    } else {
      amount = (int) diff;
      what = "second";
      if (amount < 6) {
        return "Just now";
      }
    }

    if (amount == 1) {
      if ("day".equals(what)) {
        if (isLater) {
          return "Tomorrow";
        } else {
          return "Yesterday";
        }
      } else if ("week".equals(what) || "month".equals(what) || "year".equals(what)) {
        if (isLater) {
          return "Next " + what;
        } else {
          return "Last " + what;
        }

      }
    } else {
      what += "s";
    }
    if (isLater) {
      return amount + SPACE + what + " Later";
    }
    return amount + SPACE + what + " ago";
  }

  public static boolean isEqual(Object obj1, Object obj2) {
    if (obj1 == obj2) {
      return true;
    } else if (obj1 == null) {
      return false;
    } else {
      return obj1.equals(obj2);
    }
  }

  public static boolean isNullEqual(Object obj1, Object obj2) {
    if (obj1 == obj2) {
      return true;
    } else if (obj1 == null && obj2 == null) {
      return true;
    } else if (obj1 == null) {
      return false;
    } else {
      return obj1.equals(obj2);
    }
  }

  public static boolean isParamsArrayEqual(Array<Object> oldparams, Array<Object> params) {
    if (oldparams == params) {
      return true;
    } else if (params == null || oldparams == null) {
      return false;
    } else if (oldparams.getLength() != params.getLength()) {
      return false;
    } else {
      for (int i = 0; i < params.getLength(); i++) {
        if (!isEqual(oldparams.get(i), params.get(i))) {
          return false;
        }
      }
      return true;
    }
  }
}
