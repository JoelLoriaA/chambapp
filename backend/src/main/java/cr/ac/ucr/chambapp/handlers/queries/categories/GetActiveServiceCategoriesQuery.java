package cr.ac.ucr.chambapp.handlers.queries.categories;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface GetActiveServiceCategoriesQuery {

    Result query();

    sealed interface Result {

        record Found(List<ActiveCategory> categories) implements Result {
        }
    }

    record ActiveCategory(UUID id, String name, BigDecimal minFee, BigDecimal maxFee) {
    }
}
