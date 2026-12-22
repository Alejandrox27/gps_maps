package alejandrox27.maps.graph.infrastructure.persistence;

import alejandrox27.maps.graph.domain.model.ImportGraphResult;
import alejandrox27.maps.graph.domain.model.MapEdge;
import alejandrox27.maps.graph.domain.model.MapNode;
import alejandrox27.maps.graph.domain.model.RoadNetwork;
import alejandrox27.maps.graph.domain.port.GraphStoragePort;
import alejandrox27.maps.graph.infrastructure.persistence.entity.MapEdgeEntity;
import alejandrox27.maps.graph.infrastructure.persistence.entity.MapNodeEntity;
import alejandrox27.maps.graph.infrastructure.persistence.repository.MapEdgeJpaRepository;
import alejandrox27.maps.graph.infrastructure.persistence.repository.MapNodeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PostgresGraphStorageAdapter implements GraphStoragePort {

    private final MapNodeJpaRepository nodeRepository;
    private final MapEdgeJpaRepository edgeRepository;

    @Override
    @Transactional
    public ImportGraphResult save(RoadNetwork network) {
        if (network.edges().isEmpty()) {
            return new ImportGraphResult(0, 0, 0, 0);
        }

        Set<Long> allWayIds = network.edges().stream()
                .map(MapEdge::osmWayId)
                .collect(Collectors.toSet());

        Set<Long> existingWayIds = edgeRepository.findExistingWayIds(allWayIds);

        List<MapEdge> newEdges = network.edges().stream()
                .filter(edge -> !existingWayIds.contains(edge.osmWayId()))
                .toList();

        if (newEdges.isEmpty()) {
            return new ImportGraphResult(0, 0, 0, existingWayIds.size());
        }

        Set<Long> candidateNodeIds = network.nodes().stream()
                .map(MapNode::id)
                .collect(Collectors.toSet());

        Set<Long> existingNodeIds = nodeRepository.findAllById(candidateNodeIds).stream()
                .map(MapNodeEntity::getId)
                .collect(Collectors.toSet());

        List<MapNodeEntity> nodeEntities = network.nodes().stream()
                .filter(node -> !existingNodeIds.contains(node.id()))
                .map(node -> new MapNodeEntity(node.id(), node.latitude(), node.longitude()))
                .toList();

        nodeRepository.saveAll(nodeEntities);

        List<MapEdgeEntity> edgeEntities = newEdges.stream()
                .map(edge -> new MapEdgeEntity(
                        null,
                        edge.osmWayId(),
                        edge.sourceNodeId(),
                        edge.targetNodeId(),
                        edge.distanceMeters(),
                        edge.speedKmh(),
                        edge.streetName(),
                        edge.highwayType()
                ))
                .toList();

        edgeRepository.saveAll(edgeEntities);

        int waysImported = allWayIds.size() - existingWayIds.size();
        return new ImportGraphResult(nodeEntities.size(), edgeEntities.size(), waysImported, existingWayIds.size());
    }
}