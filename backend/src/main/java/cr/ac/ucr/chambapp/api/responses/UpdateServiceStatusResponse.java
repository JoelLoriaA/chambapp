package cr.ac.ucr.chambapp.api.responses;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UpdateServiceStatusResponse(
        UUID id,
        String requestNumber,
        String previousStatus,
        String currentStatus,
        OffsetDateTime updatedAt
) {
}
