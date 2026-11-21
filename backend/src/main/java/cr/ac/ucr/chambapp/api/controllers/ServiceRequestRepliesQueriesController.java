package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceRequestRepliesResponse;
import cr.ac.ucr.chambapp.api.responses.ServiceRequestReplyResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.queries.replies.GetServiceRequestRepliesQuery;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/client/service-requests")
public class ServiceRequestRepliesQueriesController {

    private final GetServiceRequestRepliesQuery getServiceRequestRepliesQuery;

    public ServiceRequestRepliesQueriesController(GetServiceRequestRepliesQuery getServiceRequestRepliesQuery) {
        this.getServiceRequestRepliesQuery = getServiceRequestRepliesQuery;
    }

    @GetMapping("/{id}/replies")
    public ResponseEntity<?> list(@PathVariable UUID id) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        return switch (getServiceRequestRepliesQuery.query(session.id(), id)) {
            case GetServiceRequestRepliesQuery.Result.Found found -> ResponseEntity.ok(
                    new ServiceRequestRepliesResponse(found.requestStatus(), found.minFee(), found.maxFee(),
                            found.replies().stream()
                                    .map(reply -> new ServiceRequestReplyResponse(reply.id(),
                                            reply.providerEmail(), reply.proposedFee(), reply.createdAt()))
                                    .toList()));
            case GetServiceRequestRepliesQuery.Result.RequestNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
        };
    }
}
