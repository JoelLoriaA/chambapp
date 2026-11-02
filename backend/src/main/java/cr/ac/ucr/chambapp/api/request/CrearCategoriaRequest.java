package cr.ac.ucr.chambapp.api.request;

import java.math.BigDecimal;

public record CrearCategoriaRequest(
        String nombre,
        BigDecimal tarifaMinima,
        BigDecimal tarifaMaxima,
        BigDecimal porcentajeComision
) {
}
