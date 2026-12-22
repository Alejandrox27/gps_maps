package alejandrox27.maps.graph.infrastructure.web;

import alejandrox27.maps.common.mediator.Mediator;
import alejandrox27.maps.graph.application.command.importarea.ImportAreaCommand;
import alejandrox27.maps.graph.domain.model.BoundingBox;
import alejandrox27.maps.graph.domain.model.ImportGraphResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/graph")
@RequiredArgsConstructor
@Tag(name = "Graph")
public class GraphController {

    private final Mediator mediator;

    @PostMapping("/import")
    @Operation(
            summary = "Importar red vial desde Overpass API",
            description = "Descarga los nodos y calles transitables dentro del cuadro de coordenadas indicado y los almacena en PostgreSQL sin duplicar vías ya importadas."
    )
    public ImportGraphResult importArea(@Valid @RequestBody ImportAreaRequest request) {
        BoundingBox bbox = new BoundingBox(
                request.minLat(),
                request.minLon(),
                request.maxLat(),
                request.maxLon()
        );
        return mediator.dispatch(new ImportAreaCommand(bbox));
    }
}