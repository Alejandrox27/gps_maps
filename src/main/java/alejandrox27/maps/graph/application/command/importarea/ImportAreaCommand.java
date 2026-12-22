package alejandrox27.maps.graph.application.command.importarea;

import alejandrox27.maps.common.mediator.Request;
import alejandrox27.maps.graph.domain.model.BoundingBox;
import alejandrox27.maps.graph.domain.model.ImportGraphResult;

public record ImportAreaCommand(BoundingBox boundingBox) implements Request<ImportGraphResult> {}