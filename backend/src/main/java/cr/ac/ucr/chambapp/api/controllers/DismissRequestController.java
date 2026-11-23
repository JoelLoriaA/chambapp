package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.dismissals.DismissRequestHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/service-provider/service-requests")
public class DismissRequestController {

    private final DismissRequestHandler dismissRequestHandler;

    public DismissRequestController(DismissRequestHandler dismissRequestHandler) {
        this.dismissRequestHandler = dismissRequestHandler;
    }

    @PostMapping("/{id}/dismissals")
    public ResponseEntity<?> dismiss(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        return switch (dismissRequestHandler.handle(new DismissRequestHandler.Command(session.id(), id))) {
            case DismissRequestHandler.Result.Dismissed ignored -> ResponseEntity.noContent().build();
            case DismissRequestHandler.Result.RequestNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
            case DismissRequestHandler.Result.AlreadyReplied ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUEST_ALREADY_REPLIED, correlationId));
            case DismissRequestHandler.Result.NotAvailable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUEST_NOT_AVAILABLE, correlationId));
        };
    }
}
