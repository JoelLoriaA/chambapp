package cr.ac.ucr.chambapp.api.request;

import java.util.UUID;

public record CreateServiceRequestRequest(
        UUID categoryId,
        UUID cantonId,
        String addressDetail,
        String description
) {
}
