package alejandrox27.maps.graph.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "map_edges",
        indexes = {
                @Index(name = "idx_map_edges_source", columnList = "source_node_id"),
                @Index(name = "idx_map_edges_target", columnList = "target_node_id"),
                @Index(name = "idx_map_edges_osm_way", columnList = "osm_way_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MapEdgeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "osm_way_id", nullable = false)
    private Long osmWayId;

    @Column(name = "source_node_id", nullable = false)
    private Long sourceNodeId;

    @Column(name = "target_node_id", nullable = false)
    private Long targetNodeId;

    @Column(name = "distance_meters", nullable = false)
    private double distanceMeters;

    @Column(name = "speed_kmh", nullable = false)
    private double speedKmh;

    @Column(name = "street_name")
    private String streetName;

    @Column(name = "highway_type")
    private String highwayType;
}