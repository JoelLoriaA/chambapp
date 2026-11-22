package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientServiceCategoryResponse(UUID id, String name, BigDecimal minFee, BigDecimal maxFee) {
}
