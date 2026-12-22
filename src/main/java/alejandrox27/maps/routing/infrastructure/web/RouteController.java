package alejandrox27.maps.routing.infrastructure.web;

import alejandrox27.maps.common.mediator.Mediator;
import alejandrox27.maps.routing.application.command.reloadgraph.ReloadGraphCommand;
import alejandrox27.maps.routing.application.command.reloadgraph.ReloadGraphCommand.ReloadGraphResult;
import alejandrox27.maps.routing.application.query.calculateroute.CalculateRouteQuery;
import alejandrox27.maps.routing.domain.model.RouteMode;
import alejandrox27.maps.routing.domain.model.RouteResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Validated
@Tag(name = "Routes")
public class RouteController {

    private final Mediator mediator;

    @GetMapping
    @Operation(
            summary = "Calcular ruta óptima con Dijkstra",
            description = "Encuentra los nodos más cercanos a origen/destino y calcula la ruta más corta (DISTANCE) o más rápida (TIME)."
    )
    public RouteResult calculateRoute(
            @Parameter(example = "4.6084100")
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") double fromLat,
            @Parameter(example = "-74.1475858")
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") double fromLon,
            @Parameter(example = "4.6162633")
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") double toLat,
            @Parameter(example = "-74.1534110")
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") double toLon,
            @Parameter(description = "Criterio de optimización: DISTANCE o TIME", example = "DISTANCE")
            @RequestParam(defaultValue = "DISTANCE") RouteMode mode
    ) {
        return mediator.dispatch(new CalculateRouteQuery(fromLat, fromLon, toLat, toLon, mode));
    }

    @PostMapping("/reload")
    @Operation(
            summary = "Recargar el grafo en memoria",
            description = "Vuelve a leer nodos y aristas desde PostgreSQL después de importar una nueva zona."
    )
    public ReloadGraphResult reloadGraph() {
        return mediator.dispatch(new ReloadGraphCommand());
    }
}