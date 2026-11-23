package cr.ac.ucr.chambapp.api.responses;

import java.util.UUID;

public record RegisterClientAccountResponse(
        UUID id,
        String fullName,
        String phone,
        String email) {
}
