package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ServiceTrackingResponse(
        UUID id,
        String requestNumber,
        String categoryName,
        String provinceName,
        String cantonName,
        BigDecimal finalFee,
        String status,
        String allowedNextStatus,
        String clientEmail,
        String providerEmail,
        String addressDetail,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
