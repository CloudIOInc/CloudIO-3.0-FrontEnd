
package io.cloudio.client.expression.functions;

import java.util.List;

import com.google.gwt.i18n.client.NumberFormat;

import io.cloudio.client.expression.Function;
import io.cloudio.client.expression.IContext;

public class ClientSideFormat extends Function<Object, Object> {
  private static final int UNIT = 1000;
  private static String[] c = new String[] { "K", "M", "B", "T", "Q", "!" };

  public ClientSideFormat() {
    super("format", 1, 2);
  }

  @Override
  public Object eval(List<Object> parameters, IContext context) {
    Object obj = parameters.get(0);
    String result = null;
    if (obj instanceof Number) {
      Number d = (Number) obj;
      String format = null;
      if (parameters.size() == 2)
        format = (String) parameters.get(1);
      if (format == null || "".equals(format.trim())) {
        format = "#";
      }
      if ("M".equalsIgnoreCase(format)) {
        result = toMetrics(d.doubleValue(), 0);
      } else if ("T".equalsIgnoreCase(format)) {
        result = toTime(d.longValue());
      } else if ("B".equalsIgnoreCase(format)) {
        result = toByteCount(d.longValue());
      } else {
        NumberFormat nf = NumberFormat.getFormat(format);
        result = nf.format(d.doubleValue());
      }
    }
    return result;
  }

  private static String toMetrics(double n, int iteration) {
    if (n < 1000d && iteration == 0) {
      return Math.round(n) + "";
    }
    double d = ((long) n / 100) / 10.0;
    boolean isRound = (d * 10) % 10 == 0;
    // true if the decimal part is equal to 0 (then it's trimmed anyway)
    return (d < 1000 ? // this determines the class, i.e. 'k', 'm' etc
            ((d > 99.9 || isRound || (!isRound && d > 9.99) ?
            // this decides whether to trim the decimals
                    Math.round(d) : d + "") + "" + c[iteration])
            : toMetrics(d, iteration + 1));
  }

  public static String toTime(long ms) {
    if (ms <= 0) {
      return "";
    }
    if (ms < 1000) {
      return ms + " ms";
    }
    long seconds = ms / 1000;
    if (seconds < 60) {
      return seconds + " second" + (seconds == 1 ? "" : "s");
    } else {
      long minutes = seconds / 60;
      if (minutes < 60) {
        seconds -= minutes * 60;
        return minutes + " minute" + (minutes == 1 ? "" : "s") + " " + toTime(seconds * 1000);
      } else {
        long hours = minutes / 60;
        if (hours < 24) {
          minutes -= hours * 60;
          return hours + " hour" + (hours == 1 ? "" : "s") + " " + toTime(minutes * 60 * 1000);
        } else {
          long days = hours / 24;
          hours -= days * 24;
          return days + " day" + (days == 1 ? "" : "s") + " " + toTime(hours * 60 * 60 * 1000);
        }
      }
    }
  }

  public static String toByteCount(long bytes) {
    if (bytes < UNIT) return bytes + " B";
    int exp = (int) (Math.log(bytes) / Math.log(UNIT));
    char pre = "kMGTPE".charAt(exp - 1);

    double roundOff = (double) Math.round(bytes / Math.pow(UNIT, exp) * 10) / 10;
    return roundOff + " " + pre + "B";
  }

}
