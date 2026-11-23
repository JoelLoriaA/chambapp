package cr.ac.ucr.chambapp.handlers.commands.verification;

import java.util.UUID;

public interface RejectProviderProfileHandler {

    Result handle(Command command);

    record Command(UUID profileId, UUID administratorId, String reason) {
    }

    sealed interface Result {

        record Rejected(ApproveProviderProfileHandler.ProviderProfileSummary profile) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record ReasonTooLong(int maxLength) implements Result {
        }

        record ProfileNotFound() implements Result {
        }

        record ProfileNotPending(String status) implements Result {
        }
    }
}
