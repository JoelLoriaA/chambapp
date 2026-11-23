package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.PendingProviderProfileResponse;
import cr.ac.ucr.chambapp.handlers.queries.verification.GetPendingProviderProfilesQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/admin/provider-profiles")
public class PendingProviderProfileQueriesController {

    private final GetPendingProviderProfilesQuery getPendingProviderProfilesQuery;

    public PendingProviderProfileQueriesController(GetPendingProviderProfilesQuery getPendingProviderProfilesQuery) {
        this.getPendingProviderProfilesQuery = getPendingProviderProfilesQuery;
    }

    // An empty list is what the screen turns into the FA-03 notice.
    @GetMapping
    public ResponseEntity<List<PendingProviderProfileResponse>> list() {
        return switch (getPendingProviderProfilesQuery.query()) {
            case GetPendingProviderProfilesQuery.Result.Found found -> ResponseEntity.ok(found.profiles().stream()
                    .map(profile -> new PendingProviderProfileResponse(profile.id(), profile.fullName(),
                            profile.identificationNumber(), profile.email(), profile.phone(),
                            profile.categoryNames(), profile.coverageCantons(), profile.registeredAt()))
                    .toList());
        };
    }
}
