package cr.ac.ucr.chambapp.handlers.commands.dismissals;

import java.util.UUID;

public interface DismissRequestHandler {

    Result handle(Command command);

    record Command(UUID providerId, UUID requestId) {
    }

    sealed interface Result {

        record Dismissed() implements Result {
        }

        record RequestNotFound() implements Result {
        }

        record AlreadyReplied() implements Result {
        }

        record NotAvailable() implements Result {
        }
    }
}
