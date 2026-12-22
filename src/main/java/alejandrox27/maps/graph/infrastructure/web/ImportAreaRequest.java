package alejandrox27.maps.graph.infrastructure.web;

import jakarta.validation.constraints.NotNull;

public record ImportAreaRequest(
        @NotNull(message = "minLat es obligatorio") Double minLat,
        @NotNull(message = "minLon es obligatorio") Double minLon,
        @NotNull(message = "maxLat es obligatorio") Double maxLat,
        @NotNull(message = "maxLon es obligatorio") Double maxLon
) {}