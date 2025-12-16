
package gwt.react.client.proptypes;

import static io.cloudio.client.metadata.records.MetaProps.itemType;

import gwt.interop.utils.client.plainobjects.JsPlainObj;
import gwt.interop.utils.shared.JsHelper;
import gwt.interop.utils.shared.collections.StringMap;
import gwt.react.client.components.StatelessComponent;
import gwt.react.client.elements.ReactElementChildren;
import io.cloudio.client.Console;
import io.cloudio.client.components.ActionCallback;
import io.cloudio.client.context.IOContext;
import io.cloudio.client.context.PlatformContext;
import io.cloudio.client.data.AbstractDataStore;
import io.cloudio.client.data.Record;
import io.cloudio.client.immutablejs.Immutable;
import io.cloudio.client.immutablejs.List;
import io.cloudio.client.immutablejs.Map;
import io.cloudio.client.immutablejs.StoreHelper;
import io.cloudio.client.metadata.Platform;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class BaseProps extends JsPlainObj {

  @JsOverlay
  public final BaseProps clone() {
    BaseProps props = new BaseProps();
    JsHelper.assign(props, this);
    return props;
  }

  @JsOverlay
  public final static BaseProps make(Map<Object> md, BaseProps p) {
    BaseProps props = new BaseProps();
    JsHelper.assign(props, p);
    props.md = md;

    if (md != null) {
      Object obj = md.get("children");
      if (obj == null || !(obj instanceof List)) {
        if (obj != null) {
          Console.error("md.children is not a List");
          Console.log(md);
        }
        obj = Immutable.List();
      }
      props.mdchildren = (List) obj;
      if ("io.Page".equals(itemType(md))) {
        props.key = md.get("pageCode");
      } else {
        props.key = md.get("itemId");
      }
      String ds = md.get("dataSource");
      boolean useExistingDataSource = "Y".equals(md.get("useExistingDataSource"));
      if ((ds != null && ds.trim().length() > 0) || useExistingDataSource) {
        AbstractDataStore dataStore = AbstractDataStore.getStoreForItemData(md, false, p.pageState, p.record,
                (PlatformContext) p.platform);
        props.dataStore = dataStore;
      }
      String comboDataSource = md.get("comboDataSource");
      if (comboDataSource != null && comboDataSource.trim().length() > 0) {
        AbstractDataStore dataStore = AbstractDataStore.getStoreForItemData(md, false, p.pageState, null,
                (PlatformContext) p.platform);
        props.comboDataStore = dataStore;
      }
      String lovDataSource = md.get("lovDataSource");
      if (lovDataSource != null && lovDataSource.trim().length() > 0) {
        AbstractDataStore dataStore = AbstractDataStore.getStoreForItemData(md, false, p.pageState, null,
                (PlatformContext) p.platform);
        props.lovDataStore = dataStore;
      }
    } else {
      Console.error("NULL metadata passed!");
    }
    return props;
  }

  @JsOverlay
  public final static BaseProps make(Map<Object> md, Record record, BaseProps p) {
    BaseProps props = BaseProps.make(md, p);
    if (record != null) {
      props.record = record;
    }
    return props;
  }

  public ActionCallback actionCallback;
  public ReactElementChildren children;
  public AbstractDataStore dataStore, comboDataStore, lovDataStore;
  public String key, iokey;
  public Map<Object> md;
  public List<Map<Object>> mdchildren;
  public StoreHelper mdHelper;
  public String pageId;
  public double pageLevel;
  public String pageState;
  public boolean dyna;
  public Platform platform;
  public StringMap<StatelessComponent<BaseProps>> rc;
  public Record record;
  public List<Record> records;
  public Object ref;
  public IOContext iox;
  public StoreHelper uiHelper;
  public Map<Object> uimd;

  @JsOverlay
  public final boolean is(String key) {
    if (!hasKey(key)) {
      return false;
    }
    return (boolean) getBool(key);
  }
}
