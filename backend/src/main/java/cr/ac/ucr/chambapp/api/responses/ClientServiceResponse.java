package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ClientServiceResponse(UUID id, String requestNumber, String categoryName, String provinceName,
                                    String cantonName, String providerEmail, BigDecimal finalFee, String status,
                                    OffsetDateTime createdAt) {
}
