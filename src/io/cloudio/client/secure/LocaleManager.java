
package io.cloudio.client.secure;

import java.util.Date;

import com.google.gwt.i18n.client.LocaleInfo;
import com.google.gwt.user.client.Cookies;
import com.google.gwt.user.client.Window;

import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")

public class LocaleManager {

  private static LocaleManager me = new LocaleManager();

  public static LocaleManager get() {
    return me;
  }

  private final static String DEFAULT_LOCALE = "en";

  private static final Date LOCALE_COOKIE_EXPIRY = new Date(new Date().getTime() + 365 * 24 * 60 * 60);

  public void onLanguageChange(String language, boolean reload) {
    setLocaleCookie(language, reload);
  }

  private boolean setLocaleCookie(String localeName, boolean reload) {
    if (localeName == null) {
      localeName = DEFAULT_LOCALE;
    }

    String cookieValue = Cookies.getCookie(LocaleInfo.getLocaleCookieName());
    if (cookieValue == null || !cookieValue.equals(localeName)) {
      Cookies.removeCookie(LocaleInfo.getLocaleCookieName());
      Cookies.setCookie(LocaleInfo.getLocaleCookieName(), localeName, LOCALE_COOKIE_EXPIRY); // override
      if (cookieValue != null) {
        Session.get().updateLocale(localeName);
        reload = true;
      }
    }
    if (reload) {
      Window.Location.reload();
    }
    return true;
  }

  public String getCurrentLocaleValue() {
    String localeName = Cookies.getCookie(LocaleInfo.getLocaleCookieName());
    if (localeName == null) {
      localeName = LocaleInfo.getCurrentLocale().getLocaleName();
    }
    if (localeName == null || localeName.equals("default") || localeName.equals("en")) {
      localeName = DEFAULT_LOCALE;
    }
    return localeName;
  }

  public String getActiveLanguage() {
    String l = getCurrentLocaleValue();
    // if (l != null && l.indexOf("_") != -1) {
    // l = l.substring(0, l.indexOf("_"));
    // }
    return l;
  }

  /*
   * JsPlainObj[] languages = null; public JsPlainObj[] getLanguages() { if
   * (languages == null) { ArrayList list = new ArrayList<JsPlainObj>();
   * String[] locales = LocaleInfo.getAvailableLocaleNames(); String display;
   * boolean enabled = false; for (String localeName : locales) { display =
   * LocaleInfo.getLocaleNativeDisplayName(localeName); if (display == null ||
   * !localeName.contains("_")) { continue; } enabled = false; for (String lang
   * : enabledLanguages.split(",")) { if (localeName.startsWith(lang)) { enabled
   * = true; break; } } if (!enabled) { continue; }
   * list.add(JsPlainObj.$jsPlainObj("value", localeName, "label", display));
   * languages = (JsPlainObj[]) list.toArray(); } } return languages; }
   */

}
