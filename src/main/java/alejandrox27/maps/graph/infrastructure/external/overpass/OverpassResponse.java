package alejandrox27.maps.graph.infrastructure.external.overpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OverpassResponse(List<Element> elements) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Element(
            String type,
            Long id,
            Double lat,
            Double lon,
            List<Long> nodes,
            Map<String, String> tags
    ) {}
}