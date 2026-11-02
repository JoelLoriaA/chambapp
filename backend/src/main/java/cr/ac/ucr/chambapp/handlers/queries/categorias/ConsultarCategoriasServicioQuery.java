package cr.ac.ucr.chambapp.handlers.queries.categorias;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ConsultarCategoriasServicioQuery {

    Result query();

    record Result(List<Categoria> categorias) {
    }

    record Categoria(UUID id, String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                     BigDecimal porcentajeComision, boolean activa) {
    }
}
