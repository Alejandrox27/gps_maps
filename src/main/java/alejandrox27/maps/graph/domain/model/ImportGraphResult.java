package alejandrox27.maps.graph.domain.model;

public record ImportGraphResult(
        int nodesImported,
        int edgesImported,
        int waysImported,
        int waysSkipped
) {}