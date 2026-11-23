package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ServiceCategoryResponse;
import cr.ac.ucr.chambapp.handlers.queries.categories.GetServiceCategoriesQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/admin/service-categories")
public class ServiceCategoryQueriesController {

    private final GetServiceCategoriesQuery getServiceCategoriesQuery;

    public ServiceCategoryQueriesController(GetServiceCategoriesQuery getServiceCategoriesQuery) {
        this.getServiceCategoriesQuery = getServiceCategoriesQuery;
    }

    @GetMapping
    public ResponseEntity<List<ServiceCategoryResponse>> list() {
        return switch (getServiceCategoriesQuery.query()) {
            case GetServiceCategoriesQuery.Result.Found found -> ResponseEntity.ok(found.categories().stream()
                    .map(category -> new ServiceCategoryResponse(category.id(), category.name(),
                            category.minFee(), category.maxFee(), category.commissionPercentage(),
                            category.active(), category.pendingRequestCount()))
                    .toList());
        };
    }
}
