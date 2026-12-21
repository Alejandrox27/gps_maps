package alejandrox27.maps.places.domain.port;

import alejandrox27.maps.places.domain.model.PlaceResult;

import java.util.List;

public interface GeocodingPort {
    List<PlaceResult> search (String query);
}
