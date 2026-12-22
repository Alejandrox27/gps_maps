package alejandrox27.maps.graph.infrastructure.persistence.repository;

import alejandrox27.maps.graph.infrastructure.persistence.entity.MapNodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MapNodeJpaRepository extends JpaRepository<MapNodeEntity, Long> {}