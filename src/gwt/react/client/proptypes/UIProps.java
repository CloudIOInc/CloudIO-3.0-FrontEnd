
package gwt.react.client.proptypes;

import gwt.interop.utils.client.plainobjects.JsPlainObj;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class UIProps extends JsPlainObj {

  public double width;
  public double height;

}
