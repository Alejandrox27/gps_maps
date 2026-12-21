package alejandrox27.maps.places.infrastructure.web;

import alejandrox27.maps.common.mediator.Mediator;
import alejandrox27.maps.places.application.query.search.SearchPlacesQuery;
import alejandrox27.maps.places.domain.model.PlaceResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
@Validated
@Tag(name = "Places")
public class PlaceController {
    private final Mediator mediator;

    @GetMapping("/search")
    @Operation(
            summary = "Buscar lugares por texto",
            description = "Consulta Nominatim (OpenStreetMap) y devuelve hasta 5 coincidencias con coordenadas y tipo."
    )
    public List<PlaceResult> searchPlaces(
            @Parameter(description = "Nombre o dirección del lugar", example = "Kennedy")
            @RequestParam @NotBlank(message = "El parámetro 'q' es obligatorio") String q)
    {
        return mediator.dispatch(new SearchPlacesQuery(q));
    }
}
