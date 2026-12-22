package alejandrox27.maps.routing.domain.model;

public record GraphEdge(
        long targetNodeId,
        double distanceMeters,
        double speedKmh,
        String streetName
) {
    public double durationSeconds() {
        double safeSpeedKmh = speedKmh > 0 ? speedKmh : 30.0;
        double metersPerSecond = safeSpeedKmh / 3.6;
        return distanceMeters / metersPerSecond;
    }

    public double weight(RouteMode mode) {
        return mode == RouteMode.TIME ? durationSeconds() : distanceMeters;
    }
}