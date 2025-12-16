
package io.cloudio.client.context;

import gwt.react.client.proptypes.BaseProps;
import io.cloudio.client.metadata.EventBus;
import io.cloudio.client.metadata.IOReactAPI;
import io.cloudio.client.metadata.StateService;
import jsinterop.annotations.JsType;

@JsType(namespace = "iocontext")
public class IOContext extends EventBus {
  public StateService stateService;
  public PlatformContext platform;
  public String pageId;
  public String pageState;
  public IOPage page;
  public IOContext parent;

  public static IOContext create(String pageId, String pageState, IOPage page, BaseProps rootProps, IOContext parent) {
    IOContext io = new IOContext();
    io.pageId = pageId;
    io.pageState = pageState;
    io.page = page;
    io.stateService = IOReactAPI.getIO().getStateService();
    rootProps.iox = io;
    io.platform = new PlatformContext(io, rootProps, parent != null ? parent.platform : null);
    io.parent = parent;
    return io;
  }

  private IOContext() {

  }
}
