package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ServiceRequestResponse;
import cr.ac.ucr.chambapp.handlers.queries.requests.GetClientServiceRequestsQuery;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/client/service-requests")
public class ServiceRequestQueriesController {

    private final GetClientServiceRequestsQuery getClientServiceRequestsQuery;

    public ServiceRequestQueriesController(GetClientServiceRequestsQuery getClientServiceRequestsQuery) {
        this.getClientServiceRequestsQuery = getClientServiceRequestsQuery;
    }

    @GetMapping
    public ResponseEntity<List<ServiceRequestResponse>> list() {
        return switch (getClientServiceRequestsQuery.query(SessionContextHolder.getSession().id())) {
            case GetClientServiceRequestsQuery.Result.Found found -> ResponseEntity.ok(found.requests().stream()
                    .map(item -> new ServiceRequestResponse(item.id(), item.requestNumber(), item.categoryName(),
                            item.provinceName(), item.cantonName(), item.addressDetail(), item.description(),
                            item.status(), item.minFee(), item.maxFee(), item.createdAt()))
                    .toList());
        };
    }
}
