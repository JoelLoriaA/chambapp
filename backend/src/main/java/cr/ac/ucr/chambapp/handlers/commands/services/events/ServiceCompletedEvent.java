package cr.ac.ucr.chambapp.handlers.commands.services.events;

import java.math.BigDecimal;
import java.util.UUID;

public record ServiceCompletedEvent(
        UUID serviceId,
        UUID requestId,
        UUID clientId,
        UUID providerId,
        BigDecimal finalFee
) {
}
