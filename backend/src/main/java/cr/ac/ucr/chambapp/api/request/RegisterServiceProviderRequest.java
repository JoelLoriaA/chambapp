package cr.ac.ucr.chambapp.api.request;

import java.util.List;
import java.util.UUID;

public record RegisterServiceProviderRequest(
        String fullName,
        String identificationNumber,
        String phone,
        String email,
        String password,
        String bankAccountIban,
        List<UUID> categoryIds,
        List<UUID> cantonIds) {
}
