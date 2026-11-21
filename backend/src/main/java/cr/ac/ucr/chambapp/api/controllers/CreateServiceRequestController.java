package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.CreateServiceRequestRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceRequestResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.requests.CreateServiceRequestHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/client/service-requests")
public class CreateServiceRequestController {

    private final CreateServiceRequestHandler createServiceRequestHandler;

    public CreateServiceRequestController(CreateServiceRequestHandler createServiceRequestHandler) {
        this.createServiceRequestHandler = createServiceRequestHandler;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateServiceRequestRequest request) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        var command = new CreateServiceRequestHandler.Command(session.id(), request.categoryId(),
                request.cantonId(), request.addressDetail(), request.description());
        return switch (createServiceRequestHandler.handle(command)) {
            case CreateServiceRequestHandler.Result.Created created -> ResponseEntity.ok(
                    new ServiceRequestResponse(created.id(), created.requestNumber(), created.categoryName(),
                            created.provinceName(), created.cantonName(), created.addressDetail(),
                            created.description(), created.status(), created.minFee(), created.maxFee(),
                            created.createdAt()));
            case CreateServiceRequestHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case CreateServiceRequestHandler.Result.AddressTooLong ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.ADDRESS_TOO_LONG, correlationId));
            case CreateServiceRequestHandler.Result.DescriptionTooLong ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.DESCRIPTION_TOO_LONG, correlationId));
            case CreateServiceRequestHandler.Result.CategoryUnavailable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_CATEGORY_UNAVAILABLE, correlationId));
            case CreateServiceRequestHandler.Result.InvalidLocation ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.INVALID_LOCATION, correlationId));
        };
    }
}
