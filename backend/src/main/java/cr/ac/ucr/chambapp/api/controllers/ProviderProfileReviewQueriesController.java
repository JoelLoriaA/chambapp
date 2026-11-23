package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderProfileDetailResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.queries.verification.GetProviderProfileReviewQuery;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/admin/provider-profiles")
public class ProviderProfileReviewQueriesController {

    private final GetProviderProfileReviewQuery getProviderProfileReviewQuery;

    public ProviderProfileReviewQueriesController(GetProviderProfileReviewQuery getProviderProfileReviewQuery) {
        this.getProviderProfileReviewQuery = getProviderProfileReviewQuery;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        return switch (getProviderProfileReviewQuery.query(id)) {
            case GetProviderProfileReviewQuery.Result.Found found -> ResponseEntity.ok(
                    new ProviderProfileDetailResponse(found.profile().id(), found.profile().fullName(),
                            found.profile().identificationNumber(), found.profile().email(),
                            found.profile().phone(), found.profile().categoryNames(),
                            found.profile().coverageCantons(), found.profile().status(),
                            found.profile().rejectionReason(), found.profile().registeredAt(),
                            found.profile().decidedAt()));
            case GetProviderProfileReviewQuery.Result.ProfileNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_FOUND, session.correlationId()));
        };
    }
}
