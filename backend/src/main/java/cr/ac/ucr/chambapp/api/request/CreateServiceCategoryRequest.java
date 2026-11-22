package cr.ac.ucr.chambapp.api.request;

import java.math.BigDecimal;

public record CreateServiceCategoryRequest(
        String name,
        BigDecimal minFee,
        BigDecimal maxFee,
        BigDecimal commissionPercentage
) {
}
