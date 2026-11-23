package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.PublicServiceCategoryResponse;
import cr.ac.ucr.chambapp.handlers.queries.categories.GetActiveServiceCategoriesQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public read-only catalog for the provider sign-up (CU-02), before any session exists.
 * Precedent: {@link LocationQueriesController}. It exposes only id and name, never the fees.
 */
@RestController
@RequestMapping("/api/public/service-categories")
public class PublicServiceCategoryQueriesController {

    private final GetActiveServiceCategoriesQuery getActiveServiceCategoriesQuery;

    public PublicServiceCategoryQueriesController(GetActiveServiceCategoriesQuery getActiveServiceCategoriesQuery) {
        this.getActiveServiceCategoriesQuery = getActiveServiceCategoriesQuery;
    }

    @GetMapping
    public ResponseEntity<List<PublicServiceCategoryResponse>> list() {
        return switch (getActiveServiceCategoriesQuery.query()) {
            case GetActiveServiceCategoriesQuery.Result.Found found -> ResponseEntity.ok(found.categories().stream()
                    .map(category -> new PublicServiceCategoryResponse(category.id(), category.name()))
                    .toList());
        };
    }
}
