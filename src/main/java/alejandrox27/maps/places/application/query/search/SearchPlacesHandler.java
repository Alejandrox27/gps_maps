package alejandrox27.maps.places.application.query.search;

import alejandrox27.maps.common.mediator.RequestHandler;
import alejandrox27.maps.places.domain.model.PlaceResult;
import alejandrox27.maps.places.domain.port.GeocodingPort;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SearchPlacesHandler implements RequestHandler<SearchPlacesQuery, List<PlaceResult>> {
    private final GeocodingPort geocodingPort;

    @Override
    @Cacheable(
            value = "placesSearch",
            key = "#request.query().trim().toLowerCase()",
            condition = "#request.query() != null && !#request.query().isBlank()"
    )
    public List<PlaceResult> handle(SearchPlacesQuery request) {
        if (request.query() == null || request.query().isBlank()) {
            throw new IllegalArgumentException("The parameter 'q' can not be blank");
        }

        return geocodingPort.search(request.query().trim());
    }

    @Override
    public Class<SearchPlacesQuery> getRequestType() {
        return SearchPlacesQuery.class;
    }

}
