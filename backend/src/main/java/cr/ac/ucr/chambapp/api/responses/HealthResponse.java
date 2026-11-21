package cr.ac.ucr.chambapp.api.responses;

import java.time.OffsetDateTime;

public record HealthResponse(String status, long activeCategories, OffsetDateTime timestamp) {
}
