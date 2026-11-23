package cr.ac.ucr.chambapp.handlers.queries.availablerequests;

import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery.AvailableRequestItem;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface GetAvailableServiceRequestQuery {

    Result query(UUID providerId, UUID requestId);

    sealed interface Result {

        record Available(AvailableRequestItem request) implements Result {
        }

        record AlreadyReplied(AvailableRequestItem request, ReplyItem reply) implements Result {
        }

        record NotAvailable() implements Result {
        }

        record RequestNotFound() implements Result {
        }
    }

    record ReplyItem(UUID id, BigDecimal proposedFee, String status, OffsetDateTime createdAt) {
    }
}
