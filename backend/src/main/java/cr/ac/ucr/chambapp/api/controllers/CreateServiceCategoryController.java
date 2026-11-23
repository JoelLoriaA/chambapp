package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.CreateServiceCategoryRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceCategoryResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.categories.CreateServiceCategoryHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/admin/service-categories")
public class CreateServiceCategoryController {

    // A category that was just created cannot be used by any service request yet.
    private static final long NEW_CATEGORY_PENDING_REQUESTS = 0;

    private final CreateServiceCategoryHandler createServiceCategoryHandler;

    public CreateServiceCategoryController(CreateServiceCategoryHandler createServiceCategoryHandler) {
        this.createServiceCategoryHandler = createServiceCategoryHandler;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateServiceCategoryRequest request) {
        UUID correlationId = SessionContextHolder.getSession().correlationId();
        var command = new CreateServiceCategoryHandler.Command(request.name(), request.minFee(),
                request.maxFee(), request.commissionPercentage());
        return switch (createServiceCategoryHandler.handle(command)) {
            case CreateServiceCategoryHandler.Result.Created created -> ResponseEntity.ok(
                    new ServiceCategoryResponse(created.id(), created.name(), created.minFee(),
                            created.maxFee(), created.commissionPercentage(), created.active(),
                            NEW_CATEGORY_PENDING_REQUESTS));
            case CreateServiceCategoryHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case CreateServiceCategoryHandler.Result.NameTooLong ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.NAME_TOO_LONG, correlationId));
            case CreateServiceCategoryHandler.Result.TooManyDecimals ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.TOO_MANY_DECIMALS, correlationId));
            case CreateServiceCategoryHandler.Result.InvalidMinFee ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.INVALID_MIN_FEE, correlationId));
            case CreateServiceCategoryHandler.Result.InvalidFeeRange ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.INVALID_FEE_RANGE, correlationId));
            case CreateServiceCategoryHandler.Result.CommissionOutOfRange ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.COMMISSION_OUT_OF_RANGE, correlationId));
            case CreateServiceCategoryHandler.Result.DuplicateName duplicate -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.DUPLICATE_SERVICE_CATEGORY, correlationId,
                            duplicate.name()));
        };
    }
}
