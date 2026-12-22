package alejandrox27.maps.routing.application.command.reloadgraph;

import alejandrox27.maps.common.mediator.RequestHandler;
import alejandrox27.maps.routing.application.command.reloadgraph.ReloadGraphCommand.ReloadGraphResult;
import alejandrox27.maps.routing.domain.model.RoadGraph;
import alejandrox27.maps.routing.domain.port.RoutingGraphPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReloadGraphHandler implements RequestHandler<ReloadGraphCommand, ReloadGraphResult> {

    private final RoutingGraphPort routingGraphPort;

    @Override
    public ReloadGraphResult handle(ReloadGraphCommand request) {
        RoadGraph graph = routingGraphPort.reloadGraph();
        return new ReloadGraphResult(graph.nodeCount(), graph.edgeCount());
    }

    @Override
    public Class<ReloadGraphCommand> getRequestType() {
        return ReloadGraphCommand.class;
    }
}