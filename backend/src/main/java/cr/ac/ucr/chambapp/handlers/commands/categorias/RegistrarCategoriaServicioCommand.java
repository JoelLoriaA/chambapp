package cr.ac.ucr.chambapp.handlers.commands.categorias;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;

import java.math.BigDecimal;

public interface RegistrarCategoriaServicioCommand {

    ConsultarCategoriasServicioQuery.Categoria execute(String nombre, BigDecimal tarifaMinima,
                                                        BigDecimal tarifaMaxima,
                                                        BigDecimal porcentajeComision);
}
