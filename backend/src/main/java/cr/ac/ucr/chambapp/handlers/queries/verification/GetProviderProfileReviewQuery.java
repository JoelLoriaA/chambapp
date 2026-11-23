package cr.ac.ucr.chambapp.handlers.queries.verification;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

// The Administrator's review detail of CU-10. It is not the provider's own profile (CU-02).
public interface GetProviderProfileReviewQuery {

    Result query(UUID profileId);

    sealed interface Result {

        record Found(ProviderProfileDetail profile) implements Result {
        }

        record ProfileNotFound() implements Result {
        }
    }

    record ProviderProfileDetail(UUID id, String fullName, String identificationNumber, String email,
                                 String phone, List<String> categoryNames, List<String> coverageCantons,
                                 String status, String rejectionReason, OffsetDateTime registeredAt,
                                 OffsetDateTime decidedAt) {
    }
}
