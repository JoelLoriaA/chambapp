package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.util.UUID;

public record ServiceCategoryResponse(
        UUID id,
        String name,
        BigDecimal minFee,
        BigDecimal maxFee,
        BigDecimal commissionPercentage,
        boolean active,
        long pendingRequestCount
) {
}
