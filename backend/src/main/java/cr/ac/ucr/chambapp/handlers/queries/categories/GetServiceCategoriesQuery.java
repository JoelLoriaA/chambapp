package cr.ac.ucr.chambapp.handlers.queries.categories;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface GetServiceCategoriesQuery {

    Result query();

    sealed interface Result {

        record Found(List<ServiceCategory> categories) implements Result {
        }
    }

    record ServiceCategory(UUID id, String name, BigDecimal minFee, BigDecimal maxFee,
                           BigDecimal commissionPercentage, boolean active,
                           long pendingRequestCount) {
    }
}
