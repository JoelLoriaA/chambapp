package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceRequestResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.requests.CancelServiceRequestHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/client/service-requests")
public class CancelServiceRequestController {

    private final CancelServiceRequestHandler cancelServiceRequestHandler;

    public CancelServiceRequestController(CancelServiceRequestHandler cancelServiceRequestHandler) {
        this.cancelServiceRequestHandler = cancelServiceRequestHandler;
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        return switch (cancelServiceRequestHandler.handle(
                new CancelServiceRequestHandler.Command(session.id(), id))) {
            case CancelServiceRequestHandler.Result.Cancelled cancelled -> ResponseEntity.ok(
                    new ServiceRequestResponse(cancelled.id(), cancelled.requestNumber(),
                            cancelled.categoryName(), cancelled.provinceName(), cancelled.cantonName(),
                            cancelled.addressDetail(), cancelled.description(), cancelled.status(),
                            cancelled.minFee(), cancelled.maxFee(), cancelled.createdAt()));
            case CancelServiceRequestHandler.Result.NotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
            case CancelServiceRequestHandler.Result.NotCancellable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_CANCELLABLE, correlationId));
        };
    }
}
