package alejandrox27.maps.routing.domain.model;

import alejandrox27.maps.common.geo.GeoUtils;
import alejandrox27.maps.routing.domain.exception.RouteNotFoundException;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class RoadGraph {

    private static final double MAX_SNAP_DISTANCE_METERS = 2_000.0;

    private final Map<Long, GraphNode> nodesById;
    private final Map<Long, List<GraphEdge>> adjacency;

    public RoadGraph(Map<Long, GraphNode> nodesById, Map<Long, List<GraphEdge>> adjacency) {
        this.nodesById = Collections.unmodifiableMap(nodesById);
        this.adjacency = Collections.unmodifiableMap(adjacency);
    }

    public GraphNode getNode(long nodeId) {
        GraphNode node = nodesById.get(nodeId);
        if (node == null) {
            throw new RouteNotFoundException("No existe el nodo con id: " + nodeId);
        }
        return node;
    }

    public List<GraphEdge> getOutgoingEdges(long nodeId) {
        return adjacency.getOrDefault(nodeId, List.of());
    }

    public NearestNode findNearestNode(double latitude, double longitude) {
        if (nodesById.isEmpty()) {
            throw new RouteNotFoundException(
                    "El grafo está vacío. Importa primero una zona con POST /api/graph/import"
            );
        }

        GraphNode closest = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (GraphNode node : nodesById.values()) {
            double distance = GeoUtils.haversineMeters(
                    latitude, longitude,
                    node.latitude(), node.longitude()
            );
            if (distance < minDistance) {
                minDistance = distance;
                closest = node;
            }
        }

        if (closest == null || minDistance > MAX_SNAP_DISTANCE_METERS) {
            throw new RouteNotFoundException(
                    String.format(
                            "El punto (%.5f, %.5f) está a %.0f m de la red vial cargada (máximo permitido: %.0f m). Importa esa zona primero.",
                            latitude, longitude, minDistance, MAX_SNAP_DISTANCE_METERS
                    )
            );
        }

        return new NearestNode(closest, minDistance);
    }

    public int nodeCount() {
        return nodesById.size();
    }

    public int edgeCount() {
        return adjacency.values().stream().mapToInt(List::size).sum();
    }

    public record NearestNode(GraphNode node, double distanceMeters) {}
}