package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderProfileResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.queries.providers.GetProviderProfileQuery;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/private/service-provider/profile")
public class ProviderProfileQueriesController {

    private final GetProviderProfileQuery getProviderProfileQuery;

    public ProviderProfileQueriesController(GetProviderProfileQuery getProviderProfileQuery) {
        this.getProviderProfileQuery = getProviderProfileQuery;
    }

    @GetMapping
    public ResponseEntity<?> get() {
        Session session = SessionContextHolder.getSession();
        return switch (getProviderProfileQuery.query(session.id())) {
            case GetProviderProfileQuery.Result.Found found -> ResponseEntity.ok(
                    new ProviderProfileResponse(found.status(), found.rejectionReason(), found.bankAccountLast4()));
            case GetProviderProfileQuery.Result.NotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.PROVIDER_PROFILE_NOT_FOUND, session.correlationId()));
        };
    }
}
