package cr.ac.ucr.chambapp.api.responses;

import java.time.OffsetDateTime;

public record SaludResponse(String estado, long categoriasActivas, OffsetDateTime fecha) {
}
