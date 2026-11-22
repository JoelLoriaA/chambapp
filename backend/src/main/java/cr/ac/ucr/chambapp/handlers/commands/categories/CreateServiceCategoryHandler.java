package cr.ac.ucr.chambapp.handlers.commands.categories;

import java.math.BigDecimal;
import java.util.UUID;

public interface CreateServiceCategoryHandler {

    Result handle(Command command);

    record Command(String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage) {
    }

    sealed interface Result {

        record Created(UUID id, String name, BigDecimal minFee, BigDecimal maxFee,
                       BigDecimal commissionPercentage, boolean active) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record NameTooLong() implements Result {
        }

        record TooManyDecimals() implements Result {
        }

        record InvalidMinFee() implements Result {
        }

        record InvalidFeeRange() implements Result {
        }

        record CommissionOutOfRange() implements Result {
        }

        record DuplicateName(String name) implements Result {
        }
    }
}
