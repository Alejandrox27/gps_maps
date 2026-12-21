package alejandrox27.maps.places.infrastructure.external.nominatim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NominatimResponse (
        String name,
        @JsonProperty("display_name") String displayName,
        String lat,
        String lon,
        String type
) {}
