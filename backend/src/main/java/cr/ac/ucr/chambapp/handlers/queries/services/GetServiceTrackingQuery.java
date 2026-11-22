package cr.ac.ucr.chambapp.handlers.queries.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface GetServiceTrackingQuery {

    Result query(Query query);

    record Query(UUID accountId, UUID serviceId) {
    }

    sealed interface Result {

        record Found(ServiceTrackingDetails details) implements Result {
        }

        record ServiceNotFound() implements Result {
        }
    }

    record ServiceTrackingDetails(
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
}
