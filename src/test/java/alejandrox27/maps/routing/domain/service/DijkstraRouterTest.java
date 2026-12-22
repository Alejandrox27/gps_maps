package alejandrox27.maps.routing.domain.service;

import alejandrox27.maps.routing.domain.exception.RouteNotFoundException;
import alejandrox27.maps.routing.domain.model.GraphEdge;
import alejandrox27.maps.routing.domain.model.GraphNode;
import alejandrox27.maps.routing.domain.model.RoadGraph;
import alejandrox27.maps.routing.domain.model.RouteMode;
import alejandrox27.maps.routing.domain.model.RouteResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DijkstraRouterTest {

    private final DijkstraRouter router = new DijkstraRouter();

    @Test
    void choosesShortestDistanceVsFastestTime() {
        Map<Long, GraphNode> nodes = Map.of(
                1L, new GraphNode(1L, 4.60, -74.15),
                2L, new GraphNode(2L, 4.61, -74.15),
                3L, new GraphNode(3L, 4.62, -74.15)
        );
        Map<Long, List<GraphEdge>> adjacency = Map.of(
                1L, List.of(
                        new GraphEdge(2L, 100.0, 30.0, "Calle 42 Sur"),
                        new GraphEdge(3L, 250.0, 100.0, "Avenida Boyacá")
                ),
                2L, List.of(
                        new GraphEdge(3L, 100.0, 30.0, "Calle 42 Sur")
                )
        );
        RoadGraph graph = new RoadGraph(nodes, adjacency);

        RouteResult byDistance = router.findRoute(graph, 1L, 3L, RouteMode.DISTANCE, 0, 0);
        assertEquals(200.0, byDistance.distanceMeters(), 0.01);
        assertEquals(24.0, byDistance.durationSeconds(), 0.01);
        assertEquals(List.of("Calle 42 Sur"), byDistance.streetNames());
        assertEquals(3, byDistance.path().size());

        RouteResult byTime = router.findRoute(graph, 1L, 3L, RouteMode.TIME, 0, 0);
        assertEquals(250.0, byTime.distanceMeters(), 0.01);
        assertEquals(9.0, byTime.durationSeconds(), 0.01);
        assertEquals(List.of("Avenida Boyacá"), byTime.streetNames());
        assertEquals(2, byTime.path().size());
    }

    @Test
    void respectsOneWayStreet() {
        Map<Long, GraphNode> nodes = Map.of(
                1L, new GraphNode(1L, 4.60, -74.15),
                2L, new GraphNode(2L, 4.61, -74.15)
        );
        Map<Long, List<GraphEdge>> adjacency = Map.of(
                1L, List.of(new GraphEdge(2L, 100.0, 30.0, "Vía Un Sentido"))
        );
        RoadGraph graph = new RoadGraph(nodes, adjacency);

        assertThrows(
                RouteNotFoundException.class,
                () -> router.findRoute(graph, 2L, 1L, RouteMode.DISTANCE, 0, 0)
        );
    }

    @Test
    void returnsZeroCostWhenOriginEqualsDestination() {
        Map<Long, GraphNode> nodes = Map.of(
                1L, new GraphNode(1L, 4.60, -74.15)
        );
        RoadGraph graph = new RoadGraph(nodes, Map.of());

        RouteResult result = router.findRoute(graph, 1L, 1L, RouteMode.DISTANCE, 5.0, 5.0);
        assertEquals(0.0, result.distanceMeters());
        assertEquals(0.0, result.durationSeconds());
        assertEquals(1, result.path().size());
        assertTrue(result.streetNames().isEmpty());
    }
}