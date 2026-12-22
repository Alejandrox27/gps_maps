package alejandrox27.maps.routing.application.query.calculateroute;

import alejandrox27.maps.common.mediator.Request;
import alejandrox27.maps.routing.domain.model.RouteMode;
import alejandrox27.maps.routing.domain.model.RouteResult;

public record CalculateRouteQuery(
        double fromLat,
        double fromLon,
        double toLat,
        double toLon,
        RouteMode mode
) implements Request<RouteResult> {}