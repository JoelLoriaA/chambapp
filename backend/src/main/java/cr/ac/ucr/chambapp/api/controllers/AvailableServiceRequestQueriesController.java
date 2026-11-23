package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.AvailableServiceRequestDetailResponse;
import cr.ac.ucr.chambapp.api.responses.AvailableServiceRequestResponse;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderReplyResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestQuery;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery.AvailableRequestItem;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/service-provider/service-requests")
public class AvailableServiceRequestQueriesController {

    private final GetAvailableServiceRequestsQuery getAvailableServiceRequestsQuery;
    private final GetAvailableServiceRequestQuery getAvailableServiceRequestQuery;

    public AvailableServiceRequestQueriesController(
            GetAvailableServiceRequestsQuery getAvailableServiceRequestsQuery,
            GetAvailableServiceRequestQuery getAvailableServiceRequestQuery) {
        this.getAvailableServiceRequestsQuery = getAvailableServiceRequestsQuery;
        this.getAvailableServiceRequestQuery = getAvailableServiceRequestQuery;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        Session session = SessionContextHolder.getSession();
        return switch (getAvailableServiceRequestsQuery.query(session.id())) {
            case GetAvailableServiceRequestsQuery.Result.Found found -> ResponseEntity.ok(
                    found.requests().stream().map(AvailableServiceRequestQueriesController::toResponse).toList());
        };
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        return switch (getAvailableServiceRequestQuery.query(session.id(), id)) {
            case GetAvailableServiceRequestQuery.Result.Available available -> ResponseEntity.ok(
                    new AvailableServiceRequestDetailResponse(toResponse(available.request()), null));
            case GetAvailableServiceRequestQuery.Result.AlreadyReplied replied -> ResponseEntity.ok(
                    new AvailableServiceRequestDetailResponse(toResponse(replied.request()),
                            new ProviderReplyResponse(replied.reply().id(), replied.request().id(),
                                    replied.reply().proposedFee(), replied.reply().status(),
                                    replied.reply().createdAt())));
            case GetAvailableServiceRequestQuery.Result.NotAvailable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUEST_NOT_AVAILABLE, correlationId));
            case GetAvailableServiceRequestQuery.Result.RequestNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
        };
    }

    private static AvailableServiceRequestResponse toResponse(AvailableRequestItem item) {
        return new AvailableServiceRequestResponse(item.id(), item.requestNumber(), item.categoryName(),
                item.provinceName(), item.cantonName(), item.description(), item.minFee(), item.maxFee(),
                item.createdAt());
    }
}
