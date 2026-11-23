package cr.ac.ucr.chambapp.handlers.queries.availablerequests;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetAvailableServiceRequestsQuery {

    Result query(UUID providerId);

    sealed interface Result {

        record Found(List<AvailableRequestItem> requests) implements Result {
        }
    }

    record AvailableRequestItem(UUID id, String requestNumber, String categoryName, String provinceName,
                                String cantonName, String description, BigDecimal minFee, BigDecimal maxFee,
                                OffsetDateTime createdAt) {
    }
}
