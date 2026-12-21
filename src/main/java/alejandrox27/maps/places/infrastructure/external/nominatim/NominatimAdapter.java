package alejandrox27.maps.places.infrastructure.external.nominatim;

import alejandrox27.maps.places.domain.model.PlaceResult;
import alejandrox27.maps.places.domain.port.GeocodingPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.List;

@Component
public class NominatimAdapter implements GeocodingPort{
    private final RestClient restClient;

    public NominatimAdapter(@Qualifier("nominatimRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public List<PlaceResult> search(String query) {
        NominatimResponse[] response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("q", query)
                        .queryParam("format", "json")
                        .queryParam("limit", 5)
                        .queryParam("countrycodes", "co")
                        .build())
                .retrieve()
                .body(NominatimResponse[].class);

        if (response == null) {
            return List.of();
        }

        return Arrays.stream(response)
                .map(this::toDomain)
                .toList();
    }

    private PlaceResult toDomain(NominatimResponse r) {
        String resolvedName = (r.name() != null && !r.name().isBlank())
                ? r.name()
                : r.displayName();

        return new PlaceResult(
                resolvedName,
                r.displayName(),
                Double.parseDouble(r.lat()),
                Double.parseDouble(r.lon()),
                r.type()
        );
    }
}
