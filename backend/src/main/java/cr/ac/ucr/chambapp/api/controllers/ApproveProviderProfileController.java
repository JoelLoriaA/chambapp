package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderProfileDetailResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.verification.ApproveProviderProfileHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/admin/provider-profiles")
public class ApproveProviderProfileController {

    private final ApproveProviderProfileHandler approveProviderProfileHandler;

    public ApproveProviderProfileController(ApproveProviderProfileHandler approveProviderProfileHandler) {
        this.approveProviderProfileHandler = approveProviderProfileHandler;
    }

    @PutMapping("/{id}/approval")
    public ResponseEntity<?> approve(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        return switch (approveProviderProfileHandler.handle(
                new ApproveProviderProfileHandler.Command(id, session.id()))) {
            case ApproveProviderProfileHandler.Result.Approved approved -> ResponseEntity.ok(
                    new ProviderProfileDetailResponse(approved.profile().id(), approved.profile().fullName(),
                            approved.profile().identificationNumber(), approved.profile().email(),
                            approved.profile().phone(), approved.profile().categoryNames(),
                            approved.profile().coverageCantons(), approved.profile().status(),
                            approved.profile().rejectionReason(), approved.profile().registeredAt(),
                            approved.profile().decidedAt()));
            case ApproveProviderProfileHandler.Result.ProfileNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_FOUND, session.correlationId()));
            case ApproveProviderProfileHandler.Result.ProfileNotPending notPending -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_PENDING, session.correlationId(),
                            notPending.status()));
        };
    }
}
