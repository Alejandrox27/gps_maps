package alejandrox27.maps.routing.domain.service;

import alejandrox27.maps.routing.domain.exception.RouteNotFoundException;
import alejandrox27.maps.routing.domain.model.GraphEdge;
import alejandrox27.maps.routing.domain.model.GraphNode;
import alejandrox27.maps.routing.domain.model.RoadGraph;
import alejandrox27.maps.routing.domain.model.RouteMode;
import alejandrox27.maps.routing.domain.model.RoutePoint;
import alejandrox27.maps.routing.domain.model.RouteResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class DijkstraRouter {

    public RouteResult findRoute(
            RoadGraph graph,
            long startNodeId,
            long endNodeId,
            RouteMode mode,
            double snappedOriginDistanceMeters,
            double snappedDestinationDistanceMeters
    ) {
        GraphNode startNode = graph.getNode(startNodeId);
        GraphNode endNode = graph.getNode(endNodeId);

        if (startNodeId == endNodeId) {
            return new RouteResult(
                    mode,
                    startNodeId,
                    endNodeId,
                    0.0,
                    0.0,
                    snappedOriginDistanceMeters,
                    snappedDestinationDistanceMeters,
                    List.of(),
                    List.of(new RoutePoint(startNode.latitude(), startNode.longitude()))
            );
        }

        Map<Long, Double> bestCost = new HashMap<>();
        Map<Long, Long> previousNode = new HashMap<>();
        Map<Long, GraphEdge> previousEdge = new HashMap<>();

        PriorityQueue<QueueEntry> queue = new PriorityQueue<>(Comparator.comparingDouble(QueueEntry::cost));
        bestCost.put(startNodeId, 0.0);
        queue.add(new QueueEntry(startNodeId, 0.0));

        while (!queue.isEmpty()) {
            QueueEntry current = queue.poll();

            if (current.cost() > bestCost.getOrDefault(current.nodeId(), Double.POSITIVE_INFINITY)) {
                continue;
            }

            if (current.nodeId() == endNodeId) {
                break;
            }

            for (GraphEdge edge : graph.getOutgoingEdges(current.nodeId())) {
                double weight = edge.weight(mode);
                if (weight < 0) {
                    throw new IllegalStateException("Dijkstra no admite pesos negativos");
                }

                double newCost = current.cost() + weight;
                if (newCost < bestCost.getOrDefault(edge.targetNodeId(), Double.POSITIVE_INFINITY)) {
                    bestCost.put(edge.targetNodeId(), newCost);
                    previousNode.put(edge.targetNodeId(), current.nodeId());
                    previousEdge.put(edge.targetNodeId(), edge);
                    queue.add(new QueueEntry(edge.targetNodeId(), newCost));
                }
            }
        }

        if (!bestCost.containsKey(endNodeId)) {
            throw new RouteNotFoundException(
                    "No existe una ruta conectada entre los nodos " + startNodeId + " y " + endNodeId
            );
        }

        List<RoutePoint> path = new ArrayList<>();
        List<String> streetNames = new ArrayList<>();
        double totalDistanceMeters = 0.0;
        double totalDurationSeconds = 0.0;
        String lastStreet = null;

        long currentId = endNodeId;
        path.add(new RoutePoint(endNode.latitude(), endNode.longitude()));

        while (currentId != startNodeId) {
            GraphEdge edge = previousEdge.get(currentId);
            Long prevId = previousNode.get(currentId);
            if (edge == null || prevId == null) {
                throw new RouteNotFoundException("No se pudo reconstruir la ruta entre los nodos");
            }

            totalDistanceMeters += edge.distanceMeters();
            totalDurationSeconds += edge.durationSeconds();

            String street = edge.streetName();
            if (street != null && !street.isBlank() && !street.equals(lastStreet)) {
                streetNames.add(street);
                lastStreet = street;
            }

            GraphNode prevNode = graph.getNode(prevId);
            path.add(new RoutePoint(prevNode.latitude(), prevNode.longitude()));
            currentId = prevId;
        }

        Collections.reverse(path);
        Collections.reverse(streetNames);

        return new RouteResult(
                mode,
                startNodeId,
                endNodeId,
                totalDistanceMeters,
                totalDurationSeconds,
                snappedOriginDistanceMeters,
                snappedDestinationDistanceMeters,
                streetNames,
                path
        );
    }

    private record QueueEntry(long nodeId, double cost) {}
}