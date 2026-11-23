package cr.ac.ucr.chambapp.handlers.queries.providers;

import java.util.UUID;

public interface GetProviderProfileQuery {

    Result query(UUID providerId);

    sealed interface Result {

        record Found(String status, String rejectionReason, String bankAccountLast4) implements Result {
        }

        record NotFound() implements Result {
        }
    }
}
