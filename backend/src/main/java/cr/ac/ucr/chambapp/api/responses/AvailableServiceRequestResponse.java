package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AvailableServiceRequestResponse(UUID id, String requestNumber, String categoryName,
                                              String provinceName, String cantonName, String description,
                                              BigDecimal minFee, BigDecimal maxFee, OffsetDateTime createdAt) {
}
