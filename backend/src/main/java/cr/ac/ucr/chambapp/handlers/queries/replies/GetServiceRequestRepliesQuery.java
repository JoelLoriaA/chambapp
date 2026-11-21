package cr.ac.ucr.chambapp.handlers.queries.replies;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetServiceRequestRepliesQuery {

    Result query(UUID clientId, UUID requestId);

    sealed interface Result {

        record Found(String requestStatus, BigDecimal minFee, BigDecimal maxFee, List<ReplyItem> replies)
                implements Result {
        }

        record RequestNotFound() implements Result {
        }
    }

    record ReplyItem(UUID id, String providerEmail, BigDecimal proposedFee, OffsetDateTime createdAt) {
    }
}
