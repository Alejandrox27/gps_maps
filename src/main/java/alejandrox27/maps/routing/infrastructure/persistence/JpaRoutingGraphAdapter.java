package alejandrox27.maps.routing.infrastructure.persistence;

import alejandrox27.maps.graph.infrastructure.persistence.entity.MapEdgeEntity;
import alejandrox27.maps.graph.infrastructure.persistence.entity.MapNodeEntity;
import alejandrox27.maps.graph.infrastructure.persistence.repository.MapEdgeJpaRepository;
import alejandrox27.maps.graph.infrastructure.persistence.repository.MapNodeJpaRepository;
import alejandrox27.maps.routing.domain.model.GraphEdge;
import alejandrox27.maps.routing.domain.model.GraphNode;
import alejandrox27.maps.routing.domain.model.RoadGraph;
import alejandrox27.maps.routing.domain.port.RoutingGraphPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JpaRoutingGraphAdapter implements RoutingGraphPort {

    private final MapNodeJpaRepository nodeRepository;
    private final MapEdgeJpaRepository edgeRepository;

    private volatile RoadGraph cachedGraph;

    @Override
    public RoadGraph loadGraph() {
        RoadGraph current = cachedGraph;
        if (current == null) {
            synchronized (this) {
                current = cachedGraph;
                if (current == null) {
                    current = buildGraphFromDatabase();
                    cachedGraph = current;
                }
            }
        }
        return current;
    }

    @Override
    public synchronized RoadGraph reloadGraph() {
        RoadGraph graph = buildGraphFromDatabase();
        cachedGraph = graph;
        return graph;
    }

    private RoadGraph buildGraphFromDatabase() {
        List<MapNodeEntity> nodeEntities = nodeRepository.findAll();
        List<MapEdgeEntity> edgeEntities = edgeRepository.findAll();

        Map<Long, GraphNode> nodesById = new HashMap<>(nodeEntities.size());
        for (MapNodeEntity entity : nodeEntities) {
            nodesById.put(
                    entity.getId(),
                    new GraphNode(entity.getId(), entity.getLatitude(), entity.getLongitude())
            );
        }

        Map<Long, List<GraphEdge>> adjacency = new HashMap<>();
        for (MapEdgeEntity entity : edgeEntities) {
            if (!nodesById.containsKey(entity.getSourceNodeId())
                    || !nodesById.containsKey(entity.getTargetNodeId())) {
                continue;
            }
            adjacency
                    .computeIfAbsent(entity.getSourceNodeId(), k -> new ArrayList<>())
                    .add(new GraphEdge(
                            entity.getTargetNodeId(),
                            entity.getDistanceMeters(),
                            entity.getSpeedKmh(),
                            entity.getStreetName()
                    ));
        }

        adjacency.replaceAll((k, v) -> List.copyOf(v));
        RoadGraph graph = new RoadGraph(nodesById, adjacency);
        log.info("Road graph loaded into memory: {} nodes, {} edges", graph.nodeCount(), graph.edgeCount());
        return graph;
    }
}