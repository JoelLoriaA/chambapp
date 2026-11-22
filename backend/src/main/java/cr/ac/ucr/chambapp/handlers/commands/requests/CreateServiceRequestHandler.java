package cr.ac.ucr.chambapp.handlers.commands.requests;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface CreateServiceRequestHandler {

    Result handle(Command command);

    record Command(UUID clientId, UUID categoryId, UUID cantonId, String addressDetail, String description) {
    }

    sealed interface Result {

        record Created(UUID id, String requestNumber, String categoryName, String provinceName,
                       String cantonName, String addressDetail, String description, String status,
                       BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record AddressTooLong() implements Result {
        }

        record DescriptionTooLong() implements Result {
        }

        record CategoryUnavailable() implements Result {
        }

        record InvalidLocation() implements Result {
        }
    }
}
