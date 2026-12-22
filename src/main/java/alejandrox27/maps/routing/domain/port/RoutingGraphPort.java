package alejandrox27.maps.routing.domain.port;

import alejandrox27.maps.routing.domain.model.RoadGraph;

public interface RoutingGraphPort {
    RoadGraph loadGraph();
    RoadGraph reloadGraph();
}