package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ClientServiceResponse;
import cr.ac.ucr.chambapp.handlers.queries.services.GetClientServicesQuery;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/client/services")
public class ClientServiceQueriesController {

    private final GetClientServicesQuery getClientServicesQuery;

    public ClientServiceQueriesController(GetClientServicesQuery getClientServicesQuery) {
        this.getClientServicesQuery = getClientServicesQuery;
    }

    @GetMapping
    public ResponseEntity<List<ClientServiceResponse>> list() {
        return switch (getClientServicesQuery.query(SessionContextHolder.getSession().id())) {
            case GetClientServicesQuery.Result.Found found -> ResponseEntity.ok(found.services().stream()
                    .map(item -> new ClientServiceResponse(item.id(), item.requestNumber(), item.categoryName(),
                            item.provinceName(), item.cantonName(), item.providerEmail(), item.finalFee(),
                            item.status(), item.createdAt()))
                    .toList());
        };
    }
}
