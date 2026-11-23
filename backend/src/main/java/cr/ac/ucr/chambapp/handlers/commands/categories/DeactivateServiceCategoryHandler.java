package cr.ac.ucr.chambapp.handlers.commands.categories;

import java.math.BigDecimal;
import java.util.UUID;

public interface DeactivateServiceCategoryHandler {

    Result handle(Command command);

    record Command(UUID categoryId) {
    }

    sealed interface Result {

        record Deactivated(UUID id, String name, BigDecimal minFee, BigDecimal maxFee,
                           BigDecimal commissionPercentage, boolean active,
                           long pendingRequestCount) implements Result {
        }

        record NotFound() implements Result {
        }

        record AlreadyInactive() implements Result {
        }
    }
}
