package cr.ac.ucr.chambapp.handlers.queries.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetProviderServicesQuery {

    Result query(UUID providerId);

    sealed interface Result {

        record Found(List<ProviderServiceItem> services) implements Result {
        }
    }

    record ProviderServiceItem(UUID id, String requestNumber, String categoryName, String provinceName,
                               String cantonName, String addressDetail, String description,
                               String clientEmail, BigDecimal finalFee, String status,
                               OffsetDateTime createdAt) {
    }
}
