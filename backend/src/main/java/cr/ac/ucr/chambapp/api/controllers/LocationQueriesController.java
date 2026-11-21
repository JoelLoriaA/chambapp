package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.CantonResponse;
import cr.ac.ucr.chambapp.api.responses.ProvinceResponse;
import cr.ac.ucr.chambapp.handlers.queries.locations.GetProvincesQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public route: CU-02 reuses the location catalog in the provider sign-up, before any session exists.
 */
@RestController
@RequestMapping("/api/public/provinces")
public class LocationQueriesController {

    private final GetProvincesQuery getProvincesQuery;

    public LocationQueriesController(GetProvincesQuery getProvincesQuery) {
        this.getProvincesQuery = getProvincesQuery;
    }

    @GetMapping
    public ResponseEntity<List<ProvinceResponse>> list() {
        return switch (getProvincesQuery.query()) {
            case GetProvincesQuery.Result.Found found -> ResponseEntity.ok(found.provinces().stream()
                    .map(province -> new ProvinceResponse(province.id(), province.name(),
                            province.cantons().stream()
                                    .map(canton -> new CantonResponse(canton.id(), canton.name()))
                                    .toList()))
                    .toList());
        };
    }
}
