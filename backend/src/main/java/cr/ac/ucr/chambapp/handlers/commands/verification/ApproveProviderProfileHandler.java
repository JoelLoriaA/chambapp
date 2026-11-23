package cr.ac.ucr.chambapp.handlers.commands.verification;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface ApproveProviderProfileHandler {

    // The summary of the new state, shared with RejectProviderProfileHandler. It carries no persistence class.
    Result handle(Command command);

    record Command(UUID profileId, UUID administratorId) {
    }

    sealed interface Result {

        record Approved(ProviderProfileSummary profile) implements Result {
        }

        record ProfileNotFound() implements Result {
        }

        record ProfileNotPending(String status) implements Result {
        }
    }

    record ProviderProfileSummary(UUID id, String fullName, String identificationNumber, String email,
                                  String phone, List<String> categoryNames, List<String> coverageCantons,
                                  String status, String rejectionReason, OffsetDateTime registeredAt,
                                  OffsetDateTime decidedAt) {
    }
}
