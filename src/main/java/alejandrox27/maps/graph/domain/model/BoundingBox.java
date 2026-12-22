package alejandrox27.maps.graph.domain.model;

public record BoundingBox(
        double minLat,
        double minLon,
        double maxLat,
        double maxLon
) {
    private static final double MAX_SPAN_DEGREES = 0.1;

    public BoundingBox {
        if (minLat < -90 || maxLat > 90 || minLon < -180 || maxLon > 180) {
            throw new IllegalArgumentException("Las coordenadas están fuera del rango válido");
        }
        if (minLat >= maxLat || minLon >= maxLon) {
            throw new IllegalArgumentException("minLat/minLon deben ser menores que maxLat/maxLon");
        }
        if ((maxLat - minLat) > MAX_SPAN_DEGREES || (maxLon - minLon) > MAX_SPAN_DEGREES) {
            throw new IllegalArgumentException("El área solicitada es demasiado grande (máximo 0.1° por lado)");
        }
    }

}
