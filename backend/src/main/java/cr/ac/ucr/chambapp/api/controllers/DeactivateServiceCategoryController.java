package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceCategoryResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.categories.DeactivateServiceCategoryHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/admin/service-categories")
public class DeactivateServiceCategoryController {

    private final DeactivateServiceCategoryHandler deactivateServiceCategoryHandler;

    public DeactivateServiceCategoryController(DeactivateServiceCategoryHandler deactivateServiceCategoryHandler) {
        this.deactivateServiceCategoryHandler = deactivateServiceCategoryHandler;
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivate(@PathVariable UUID id) {
        UUID correlationId = SessionContextHolder.getSession().correlationId();
        return switch (deactivateServiceCategoryHandler.handle(new DeactivateServiceCategoryHandler.Command(id))) {
            case DeactivateServiceCategoryHandler.Result.Deactivated deactivated -> ResponseEntity.ok(
                    new ServiceCategoryResponse(deactivated.id(), deactivated.name(), deactivated.minFee(),
                            deactivated.maxFee(), deactivated.commissionPercentage(), deactivated.active(),
                            deactivated.pendingRequestCount()));
            case DeactivateServiceCategoryHandler.Result.NotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_CATEGORY_NOT_FOUND, correlationId));
            case DeactivateServiceCategoryHandler.Result.AlreadyInactive ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_CATEGORY_ALREADY_INACTIVE, correlationId));
        };
    }
}
