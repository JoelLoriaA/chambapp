package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ProviderServiceResponse;
import cr.ac.ucr.chambapp.handlers.queries.services.GetProviderServicesQuery;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/service-provider/services")
public class ProviderServiceQueriesController {

    private final GetProviderServicesQuery getProviderServicesQuery;

    public ProviderServiceQueriesController(GetProviderServicesQuery getProviderServicesQuery) {
        this.getProviderServicesQuery = getProviderServicesQuery;
    }

    @GetMapping
    public ResponseEntity<List<ProviderServiceResponse>> list() {
        return switch (getProviderServicesQuery.query(SessionContextHolder.getSession().id())) {
            case GetProviderServicesQuery.Result.Found found -> ResponseEntity.ok(found.services().stream()
                    .map(item -> new ProviderServiceResponse(item.id(), item.requestNumber(),
                            item.categoryName(), item.provinceName(), item.cantonName(), item.addressDetail(),
                            item.description(), item.clientEmail(), item.finalFee(), item.status(),
                            item.createdAt()))
                    .toList());
        };
    }
}
