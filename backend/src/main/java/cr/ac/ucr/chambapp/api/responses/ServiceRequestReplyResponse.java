package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ServiceRequestReplyResponse(UUID id, String providerEmail, BigDecimal proposedFee,
                                          OffsetDateTime createdAt) {
}
