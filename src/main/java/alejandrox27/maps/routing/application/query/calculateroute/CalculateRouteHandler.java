package alejandrox27.maps.routing.application.query.calculateroute;

import alejandrox27.maps.common.mediator.RequestHandler;
import alejandrox27.maps.routing.domain.model.RoadGraph;
import alejandrox27.maps.routing.domain.model.RouteResult;
import alejandrox27.maps.routing.domain.port.RoutingGraphPort;
import alejandrox27.maps.routing.domain.service.DijkstraRouter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CalculateRouteHandler implements RequestHandler<CalculateRouteQuery, RouteResult> {

    private final RoutingGraphPort routingGraphPort;
    private final DijkstraRouter dijkstraRouter = new DijkstraRouter();

    @Override
    public RouteResult handle(CalculateRouteQuery request) {
        RoadGraph graph = routingGraphPort.loadGraph();

        RoadGraph.NearestNode origin = graph.findNearestNode(request.fromLat(), request.fromLon());
        RoadGraph.NearestNode destination = graph.findNearestNode(request.toLat(), request.toLon());

        return dijkstraRouter.findRoute(
                graph,
                origin.node().id(),
                destination.node().id(),
                request.mode(),
                origin.distanceMeters(),
                destination.distanceMeters()
        );
    }

    @Override
    public Class<CalculateRouteQuery> getRequestType() {
        return CalculateRouteQuery.class;
    }
}