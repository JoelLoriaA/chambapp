package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProviderReplyResponse(UUID id, UUID requestId, BigDecimal proposedFee, String status,
                                    OffsetDateTime createdAt) {
}
