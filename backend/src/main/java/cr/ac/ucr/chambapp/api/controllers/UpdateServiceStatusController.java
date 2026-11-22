package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.UpdateServiceStatusRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.UpdateServiceStatusResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.services.UpdateServiceStatusHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/service-provider/services")
public class UpdateServiceStatusController {

    private final UpdateServiceStatusHandler updateServiceStatusHandler;

    public UpdateServiceStatusController(UpdateServiceStatusHandler updateServiceStatusHandler) {
        this.updateServiceStatusHandler = updateServiceStatusHandler;
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestBody UpdateServiceStatusRequest request) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        var command = new UpdateServiceStatusHandler.Command(session.id(), id, request.targetStatus());
        return switch (updateServiceStatusHandler.handle(command)) {
            case UpdateServiceStatusHandler.Result.Updated updated -> ResponseEntity.ok(
                    new UpdateServiceStatusResponse(updated.id(), updated.requestNumber(),
                            updated.previousStatus(), updated.currentStatus(), updated.updatedAt()));
            case UpdateServiceStatusHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case UpdateServiceStatusHandler.Result.InvalidStatusTransition invalid -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.INVALID_SERVICE_STATUS_TRANSITION, correlationId,
                            invalid.allowedNextStatus()));
            case UpdateServiceStatusHandler.Result.ServiceNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_NOT_FOUND, correlationId));
            case UpdateServiceStatusHandler.Result.ServiceAlreadyCompleted ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_ALREADY_COMPLETED, correlationId));
            case UpdateServiceStatusHandler.Result.ServiceCancelled ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_ALREADY_CANCELLED, correlationId));
        };
    }
}
