package cr.ac.ucr.chambapp.handlers.queries.verification;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface GetPendingProviderProfilesQuery {

    Result query();

    sealed interface Result {

        record Found(List<PendingProfileItem> profiles) implements Result {
        }
    }

    record PendingProfileItem(UUID id, String fullName, String identificationNumber, String email,
                              String phone, List<String> categoryNames, List<String> coverageCantons,
                              OffsetDateTime registeredAt) {
    }
}
