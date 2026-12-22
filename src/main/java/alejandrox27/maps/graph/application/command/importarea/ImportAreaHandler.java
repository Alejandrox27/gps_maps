package alejandrox27.maps.graph.application.command.importarea;

import alejandrox27.maps.common.mediator.RequestHandler;
import alejandrox27.maps.graph.domain.model.ImportGraphResult;
import alejandrox27.maps.graph.domain.model.RoadNetwork;
import alejandrox27.maps.graph.domain.port.GraphStoragePort;
import alejandrox27.maps.graph.domain.port.RoadDataPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ImportAreaHandler implements RequestHandler<ImportAreaCommand, ImportGraphResult> {

    private final RoadDataPort roadDataPort;
    private final GraphStoragePort graphStoragePort;

    @Override
    public ImportGraphResult handle(ImportAreaCommand request) {
        RoadNetwork network = roadDataPort.fetchRoads(request.boundingBox());
        return graphStoragePort.save(network);
    }

    @Override
    public Class<ImportAreaCommand> getRequestType() {
        return ImportAreaCommand.class;
    }
}