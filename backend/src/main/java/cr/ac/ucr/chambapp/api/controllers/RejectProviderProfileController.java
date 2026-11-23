package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.RejectProviderProfileRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderProfileDetailResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.verification.RejectProviderProfileHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/admin/provider-profiles")
public class RejectProviderProfileController {

    private final RejectProviderProfileHandler rejectProviderProfileHandler;

    public RejectProviderProfileController(RejectProviderProfileHandler rejectProviderProfileHandler) {
        this.rejectProviderProfileHandler = rejectProviderProfileHandler;
    }

    @PutMapping("/{id}/rejection")
    public ResponseEntity<?> reject(@PathVariable UUID id, @RequestBody RejectProviderProfileRequest request) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        return switch (rejectProviderProfileHandler.handle(
                new RejectProviderProfileHandler.Command(id, session.id(), request.reason()))) {
            case RejectProviderProfileHandler.Result.Rejected rejected -> ResponseEntity.ok(
                    new ProviderProfileDetailResponse(rejected.profile().id(), rejected.profile().fullName(),
                            rejected.profile().identificationNumber(), rejected.profile().email(),
                            rejected.profile().phone(), rejected.profile().categoryNames(),
                            rejected.profile().coverageCantons(), rejected.profile().status(),
                            rejected.profile().rejectionReason(), rejected.profile().registeredAt(),
                            rejected.profile().decidedAt()));
            case RejectProviderProfileHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case RejectProviderProfileHandler.Result.ReasonTooLong tooLong -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REASON_TOO_LONG, correlationId,
                            String.valueOf(tooLong.maxLength())));
            case RejectProviderProfileHandler.Result.ProfileNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_FOUND, correlationId));
            case RejectProviderProfileHandler.Result.ProfileNotPending notPending -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_PENDING, correlationId,
                            notPending.status()));
        };
    }
}
