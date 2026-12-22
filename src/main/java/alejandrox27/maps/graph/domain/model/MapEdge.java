package alejandrox27.maps.graph.domain.model;

public record MapEdge(
        long osmWayId,
        long sourceNodeId,
        long targetNodeId,
        double distanceMeters,
        double speedKmh,
        String streetName,
        String highwayType
) {}
