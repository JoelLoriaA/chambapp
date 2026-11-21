package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.HireProviderRequest;
import cr.ac.ucr.chambapp.api.responses.ClientServiceResponse;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.services.HireProviderHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/client/service-requests")
public class HireProviderController {

    private final HireProviderHandler hireProviderHandler;

    public HireProviderController(HireProviderHandler hireProviderHandler) {
        this.hireProviderHandler = hireProviderHandler;
    }

    @PostMapping("/{id}/hire")
    public ResponseEntity<?> hire(@PathVariable UUID id, @RequestBody HireProviderRequest request) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        var command = new HireProviderHandler.Command(session.id(), id, request.replyId());
        return switch (hireProviderHandler.handle(command)) {
            case HireProviderHandler.Result.Hired hired -> ResponseEntity.ok(
                    new ClientServiceResponse(hired.id(), hired.requestNumber(), hired.categoryName(),
                            hired.provinceName(), hired.cantonName(), hired.providerEmail(), hired.finalFee(),
                            hired.status(), hired.createdAt()));
            case HireProviderHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case HireProviderHandler.Result.RequestNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
            case HireProviderHandler.Result.AlreadyHired ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_ALREADY_HIRED, correlationId));
            case HireProviderHandler.Result.NotHireable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_HIREABLE, correlationId));
            case HireProviderHandler.Result.ReplyNotAvailable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REPLY_NOT_AVAILABLE, correlationId));
        };
    }
}
