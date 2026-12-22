package alejandrox27.maps.graph.domain.model;

import java.util.List;

public record RoadNetwork(List<MapNode> nodes, List<MapEdge> edges) {}