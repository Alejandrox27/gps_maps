package alejandrox27.maps.graph.infrastructure.persistence.repository;

import alejandrox27.maps.graph.infrastructure.persistence.entity.MapEdgeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Set;

public interface MapEdgeJpaRepository extends JpaRepository<MapEdgeEntity, Long> {

    @Query("SELECT DISTINCT e.osmWayId FROM MapEdgeEntity e WHERE e.osmWayId IN :wayIds")
    Set<Long> findExistingWayIds(@Param("wayIds") Collection<Long> wayIds);
}