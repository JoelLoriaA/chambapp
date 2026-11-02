package cr.ac.ucr.chambapp.api.responses;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoriaServicioResponse(UUID id, String nombre, BigDecimal tarifaMinima,
                                         BigDecimal tarifaMaxima, BigDecimal porcentajeComision,
                                         boolean activa) {

    public static CategoriaServicioResponse from(ConsultarCategoriasServicioQuery.Categoria categoria) {
        return new CategoriaServicioResponse(categoria.id(), categoria.nombre(), categoria.tarifaMinima(),
                categoria.tarifaMaxima(), categoria.porcentajeComision(), categoria.activa());
    }
}
