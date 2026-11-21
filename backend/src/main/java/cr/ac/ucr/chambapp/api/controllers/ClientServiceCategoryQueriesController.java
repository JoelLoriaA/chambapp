package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.ClientServiceCategoryResponse;
import cr.ac.ucr.chambapp.handlers.queries.categories.GetActiveServiceCategoriesQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/client/service-categories")
public class ClientServiceCategoryQueriesController {

    private final GetActiveServiceCategoriesQuery getActiveServiceCategoriesQuery;

    public ClientServiceCategoryQueriesController(GetActiveServiceCategoriesQuery getActiveServiceCategoriesQuery) {
        this.getActiveServiceCategoriesQuery = getActiveServiceCategoriesQuery;
    }

    @GetMapping
    public ResponseEntity<List<ClientServiceCategoryResponse>> list() {
        return switch (getActiveServiceCategoriesQuery.query()) {
            case GetActiveServiceCategoriesQuery.Result.Found found -> ResponseEntity.ok(found.categories().stream()
                    .map(category -> new ClientServiceCategoryResponse(category.id(), category.name(),
                            category.minFee(), category.maxFee()))
                    .toList());
        };
    }
}
