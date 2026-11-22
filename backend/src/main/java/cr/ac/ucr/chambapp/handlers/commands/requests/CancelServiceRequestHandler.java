package cr.ac.ucr.chambapp.handlers.commands.requests;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface CancelServiceRequestHandler {

    Result handle(Command command);

    record Command(UUID clientId, UUID requestId) {
    }

    sealed interface Result {

        record Cancelled(UUID id, String requestNumber, String categoryName, String provinceName,
                         String cantonName, String addressDetail, String description, String status,
                         BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) implements Result {
        }

        record NotFound() implements Result {
        }

        record NotCancellable() implements Result {
        }
    }
}
