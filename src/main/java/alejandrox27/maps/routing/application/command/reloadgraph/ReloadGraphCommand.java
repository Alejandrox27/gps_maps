package alejandrox27.maps.routing.application.command.reloadgraph;

import alejandrox27.maps.common.mediator.Request;

public record ReloadGraphCommand() implements Request<ReloadGraphCommand.ReloadGraphResult> {
    public record ReloadGraphResult(int nodesLoaded, int edgesLoaded) {}
}