package alejandrox27.maps.places.application.query.search;

import alejandrox27.maps.common.mediator.Request;
import alejandrox27.maps.places.domain.model.PlaceResult;
import java.util.List;

public record SearchPlacesQuery (String query) implements Request<List<PlaceResult>> {
}
