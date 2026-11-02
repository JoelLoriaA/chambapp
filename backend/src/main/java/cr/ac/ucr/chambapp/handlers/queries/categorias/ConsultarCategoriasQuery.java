package cr.ac.ucr.chambapp.handlers.queries.categorias;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ConsultarCategoriasQuery {

    Result query();

    sealed interface Result {
        record Encontradas(List<Categoria> categorias) implements Result {
        }
    }

    record Categoria(UUID id, String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                     BigDecimal porcentajeComision, boolean activa) {
    }
}
