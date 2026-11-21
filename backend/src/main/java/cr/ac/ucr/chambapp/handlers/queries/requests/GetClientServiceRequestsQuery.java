package cr.ac.ucr.chambapp.handlers.queries.requests;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetClientServiceRequestsQuery {

    Result query(UUID clientId);

    sealed interface Result {

        record Found(List<ServiceRequestItem> requests) implements Result {
        }
    }

    record ServiceRequestItem(UUID id, String requestNumber, String categoryName, String provinceName,
                              String cantonName, String addressDetail, String description, String status,
                              BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) {
    }
}
