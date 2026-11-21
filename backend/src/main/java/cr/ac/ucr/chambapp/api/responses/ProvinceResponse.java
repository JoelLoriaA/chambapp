package cr.ac.ucr.chambapp.api.responses;

import java.util.List;
import java.util.UUID;

public record ProvinceResponse(UUID id, String name, List<CantonResponse> cantons) {
}
