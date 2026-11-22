package cr.ac.ucr.chambapp.handlers.commands.services;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface UpdateServiceStatusHandler {

    Result handle(Command command);

    record Command(UUID providerId, UUID serviceId, String targetStatus) {
    }

    sealed interface Result {

        record Updated(UUID id, String requestNumber, String previousStatus, String currentStatus,
                       OffsetDateTime updatedAt) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record ServiceNotFound() implements Result {
        }

        record InvalidStatusTransition(String currentStatus, String allowedNextStatus) implements Result {
        }

        record ServiceAlreadyCompleted() implements Result {
        }

        record ServiceCancelled() implements Result {
        }
    }
}
