package cr.ac.ucr.chambapp.handlers.commands.replies;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface ReplyToRequestHandler {

    Result handle(Command command);

    record Command(UUID providerId, UUID requestId, BigDecimal proposedFee) {
    }

    sealed interface Result {

        record Replied(UUID id, UUID requestId, BigDecimal proposedFee, String status,
                       OffsetDateTime createdAt) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record RequestNotFound() implements Result {
        }

        record AlreadyReplied() implements Result {
        }

        record NotAvailable() implements Result {
        }

        record FeeNotWholeAmount() implements Result {
        }

        record FeeOutOfRange(BigDecimal minFee, BigDecimal maxFee) implements Result {
        }
    }
}
