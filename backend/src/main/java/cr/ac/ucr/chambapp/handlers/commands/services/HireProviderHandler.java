package cr.ac.ucr.chambapp.handlers.commands.services;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface HireProviderHandler {

    Result handle(Command command);

    record Command(UUID clientId, UUID requestId, UUID replyId) {
    }

    sealed interface Result {

        record Hired(UUID id, UUID requestId, String requestNumber, String categoryName, String provinceName,
                     String cantonName, String providerEmail, BigDecimal finalFee, String status,
                     OffsetDateTime createdAt) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record RequestNotFound() implements Result {
        }

        record AlreadyHired() implements Result {
        }

        record NotHireable() implements Result {
        }

        record ReplyNotAvailable() implements Result {
        }
    }
}
