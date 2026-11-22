package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.util.List;

public record ServiceRequestRepliesResponse(String requestStatus, BigDecimal minFee, BigDecimal maxFee,
                                            List<ServiceRequestReplyResponse> replies) {
}
