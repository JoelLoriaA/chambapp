package cr.ac.ucr.chambapp.handlers.queries.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetClientServicesQuery {

    Result query(UUID clientId);

    sealed interface Result {

        record Found(List<ClientServiceItem> services) implements Result {
        }
    }

    record ClientServiceItem(UUID id, String requestNumber, String categoryName, String provinceName,
                             String cantonName, String providerEmail, BigDecimal finalFee, String status,
                             OffsetDateTime createdAt) {
    }
}
