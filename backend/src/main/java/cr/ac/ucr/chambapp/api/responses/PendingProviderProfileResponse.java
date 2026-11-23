package cr.ac.ucr.chambapp.api.responses;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PendingProviderProfileResponse(
        UUID id,
        String fullName,
        String identificationNumber,
        String email,
        String phone,
        List<String> categories,
        List<String> coverageCantons,
        OffsetDateTime registeredAt
) {
}
