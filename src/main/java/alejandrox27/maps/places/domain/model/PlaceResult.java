package alejandrox27.maps.places.domain.model;

public record PlaceResult (
        String name,
        String displayName,
        double latitude,
        double longitude,
        String type
) {

}
