package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceTrackingResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.queries.services.GetServiceTrackingQuery;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/service-provider/services")
public class ProviderServiceTrackingQueriesController {

    private final GetServiceTrackingQuery getServiceTrackingQuery;

    public ProviderServiceTrackingQueriesController(GetServiceTrackingQuery getServiceTrackingQuery) {
        this.getServiceTrackingQuery = getServiceTrackingQuery;
    }

    @GetMapping("/{id}/tracking")
    public ResponseEntity<?> tracking(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        return switch (getServiceTrackingQuery.query(new GetServiceTrackingQuery.Query(session.id(), id))) {
            case GetServiceTrackingQuery.Result.Found found -> ResponseEntity.ok(toResponse(found.details()));
            case GetServiceTrackingQuery.Result.ServiceNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_NOT_FOUND, session.correlationId()));
        };
    }

    static ServiceTrackingResponse toResponse(GetServiceTrackingQuery.ServiceTrackingDetails details) {
        return new ServiceTrackingResponse(details.id(), details.requestNumber(), details.categoryName(),
                details.provinceName(), details.cantonName(), details.finalFee(), details.status(),
                details.allowedNextStatus(), details.clientEmail(), details.providerEmail(),
                details.addressDetail(), details.createdAt(), details.updatedAt());
    }
}
