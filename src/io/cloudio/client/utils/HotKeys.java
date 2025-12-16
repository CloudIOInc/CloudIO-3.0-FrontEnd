
package io.cloudio.client.utils;

import com.google.gwt.core.client.Scheduler;
import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.EventTarget;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.event.shared.HandlerRegistration;
import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.Event.NativePreviewEvent;
import com.google.gwt.user.client.Event.NativePreviewHandler;
import com.google.gwt.user.client.History;

import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.metadata.HotKeyEventHandler;
import io.cloudio.client.metadata.Platform;
import io.cloudio.client.secure.Session;

public class HotKeys {
  private static final int F1 = 112;
  private static final int F2 = 113;
  private static final int F3 = 114;
  private static final int F4 = 115;
  private static final int F5 = 116;
  private static final int F6 = 117;
  private static final int F7 = 118;
  private static final int F8 = 119;
  private static final int F9 = 120;
  private static final int F10 = 121;
  private static final int F11 = 122;
  private static final int F12 = 123;

  private static int currentKeyCode;

  private static boolean processShortCutKey(Event e) {
    int k = e.getKeyCode();
    if (k <= 31) {
      k = currentKeyCode;
    }
    boolean processed = false;
    PlatformContext platform = Platform.get().current();

    switch (k) {
    case F1:
      // show help here
      // processed = true;
      break;
    case F6:
      // Dispatcher.forwardEvent(RapEvents.ClearRecord);
      // processed = true;
      break;
    case F7:
      // Dispatcher.forwardEvent(RapEvents.ClearStore);
      // processed = true;
      break;
    case F4:
      History.back();
      processed = true;
      break;
//    case 'L':
//      // handle lov, list, datepicker etc
//      break;
    case 'N':
      // processed = true;
      // ToolBarView.newRecord(null);
      break;
    case 'S':
      processed = true;
      if (platform != null) {
        if (platform.isDeveloperMode() && platform.canUndo() && platform.isOrgPage()) {
          platform.saveMetaData();
        } else if (!platform.isDeveloperMode()) {
          HotKeyEventHandler<Object> hotKeyEvent = platform.getHandler("S");
          if (hotKeyEvent != null) {
            hotKeyEvent.handleEvent(e, true);
          }
        }
      }
      break;
    case 'Y':
      if (platform != null) {
        if (platform.isDeveloperMode() && !isInputTarget(e)) {
          processed = true;
          if (platform.canRedo()) {
            platform.redo();
          }
        } else if (!platform.isDeveloperMode()) {
          HotKeyEventHandler<Object> hotKeyEvent = platform.getHandler("Y");
          if (hotKeyEvent != null) {
            hotKeyEvent.handleEvent(e, true);
          }
        }
      }
      break;
    case 'Z':
      if (platform != null) {
        if (platform.isDeveloperMode() && !isInputTarget(e)) {
          processed = true;
          if (!e.getShiftKey() && platform.canUndo()) {
            platform.undo();
          }
          if (e.getShiftKey() && platform.canRedo()) {
            platform.redo();
          }
        }
      }
      break;
    default:
      if (platform != null) {
        char key = (char) e.getKeyCode();
        HotKeyEventHandler<Object> hotKeyEvent = platform.getHandler(key + "");
        if (hotKeyEvent != null) {
          processed = true;
          hotKeyEvent.handleEvent(e, true);
        }
      }
      break;
    }

    return processed;
  }

  static boolean isInputTarget(Event e) {
    EventTarget et = e.getEventTarget();
    if (Element.is(et)) {
      Element ele = et.cast();
      String t = ele.getTagName();
      if ("INPUT".equalsIgnoreCase(t) || "TEXTAREA".equalsIgnoreCase(t)
              || "textbox".equalsIgnoreCase(ele.getAttribute("role"))) {
        return true;
      }
    }
    return false;
  }

  public static void init() {

    Scheduler.get().scheduleDeferred(new Scheduler.ScheduledCommand() {
      @Override
      public void execute() {
        NativePreviewHandler nph = new NativePreviewHandler() {
          @Override
          public void onPreviewNativeEvent(NativePreviewEvent event) {
            if (event.isCanceled() || event.isConsumed() || Session.get().getSessionId() == null) {
              return;
            }

            Event e = event.getNativeEvent().<Event>cast();

            if (e.getKeyCode() == KeyCodes.KEY_BACKSPACE) {
              if (!isInputTarget(e)) {
                event.consume();
                event.cancel();
                e.preventDefault();
              }
            }

            if (event.getTypeInt() != Event.ONKEYDOWN) {
              return;
            }

            currentKeyCode = e.getKeyCode();

            if (e.getKeyCode() >= F1 && e.getKeyCode() <= F12) {
              if (processShortCutKey(e)) {
                event.cancel();
                e.stopPropagation();
                e.preventDefault();
              }
              return;
            } else if ((e.getCtrlKey() || e.getMetaKey()) && !e.getAltKey()) {
              if (processShortCutKey(e)) {
                event.cancel();
                e.stopPropagation();
                e.preventDefault();
              }
              return;
            }
          }

        };
        HandlerRegistration hr = Event.addNativePreviewHandler(nph);
      }
    });
  }

}
