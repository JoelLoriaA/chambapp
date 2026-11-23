package cr.ac.ucr.chambapp.api.responses;

import java.util.UUID;

public record RegisterServiceProviderResponse(
        UUID id,
        String fullName,
        String phone,
        String email,
        String bankAccountLast4,
        String status) {
}
