package cr.ac.ucr.chambapp.api.responses;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoriaResponse(
        UUID id,
        String nombre,
        BigDecimal tarifaMinima,
        BigDecimal tarifaMaxima,
        BigDecimal porcentajeComision,
        boolean activa
) {
}
