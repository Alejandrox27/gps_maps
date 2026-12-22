package alejandrox27.maps.routing.domain.model;

import java.util.List;

public record RouteResult(
        RouteMode mode,
        long originNodeId,
        long destinationNodeId,
        double distanceMeters,
        double durationSeconds,
        double snappedOriginDistanceMeters,
        double snappedDestinationDistanceMeters,
        List<String> streetNames,
        List<RoutePoint> path
) {}