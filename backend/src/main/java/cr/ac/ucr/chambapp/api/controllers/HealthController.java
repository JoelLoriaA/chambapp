package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.HealthResponse;
import cr.ac.ucr.chambapp.handlers.queries.health.GetHealthQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/public/health")
public class HealthController {

    private final GetHealthQuery getHealthQuery;

    public HealthController(GetHealthQuery getHealthQuery) {
        this.getHealthQuery = getHealthQuery;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> get() {
        return switch (getHealthQuery.query()) {
            case GetHealthQuery.Result.Available available -> ResponseEntity.ok(
                    new HealthResponse("OK", available.activeCategories(), OffsetDateTime.now()));
        };
    }
}
