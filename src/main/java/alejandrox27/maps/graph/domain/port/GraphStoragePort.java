package alejandrox27.maps.graph.domain.port;

import alejandrox27.maps.graph.domain.model.ImportGraphResult;
import alejandrox27.maps.graph.domain.model.RoadNetwork;

public interface GraphStoragePort {
    ImportGraphResult save(RoadNetwork network);
}