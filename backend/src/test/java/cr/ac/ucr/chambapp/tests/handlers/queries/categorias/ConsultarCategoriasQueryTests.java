package cr.ac.ucr.chambapp.tests.handlers.queries.categorias;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasQuery;
import cr.ac.ucr.chambapp.handlers.queries.categorias.impl.ConsultarCategoriasQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConsultarCategoriasQueryTests {

    private static final int CATEGORIAS_ESPERADAS = 4;
    private static final int INDICE_TERCERA_CATEGORIA = 2;
    private static final int INDICE_CUARTA_CATEGORIA = 3;

    @Mock
    private CategoriaServicioRepository repository;
    @InjectMocks
    private ConsultarCategoriasQueryImpl consultarCategoriasQuery;

    @Test
    public void consultarCategoriasDebeDevolverTodasConSuEstado() {
        CategoriaServicioEntity flete = new CategoriaServicioEntity(
                "Flete", new BigDecimal("25000"), new BigDecimal("50000"), new BigDecimal("12"));
        CategoriaServicioEntity limpieza = new CategoriaServicioEntity(
                "Limpieza de tanque séptico", new BigDecimal("60000"),
                new BigDecimal("120000"), new BigDecimal("10"));
        CategoriaServicioEntity reparacion = new CategoriaServicioEntity(
                "Reparación de urgencia", new BigDecimal("20000"),
                new BigDecimal("45000"), new BigDecimal("15"));
        CategoriaServicioEntity inactiva = new CategoriaServicioEntity(
                "Servicio inactivo", new BigDecimal("1000"), new BigDecimal("2000"), new BigDecimal("5"));
        List<CategoriaServicioEntity> entidades = List.of(flete, limpieza, reparacion, inactiva);
        when(repository.findAllByOrderByNombreAsc()).thenReturn(entidades);

        ConsultarCategoriasQuery.Result result = consultarCategoriasQuery.query();

        ConsultarCategoriasQuery.Result.Encontradas encontradas =
                assertInstanceOf(ConsultarCategoriasQuery.Result.Encontradas.class, result);
        assertEquals(CATEGORIAS_ESPERADAS, encontradas.categorias().size());
        assertEquals("Flete", encontradas.categorias().get(0).nombre());
        assertEquals("Limpieza de tanque séptico", encontradas.categorias().get(1).nombre());
        assertEquals("Reparación de urgencia",
                encontradas.categorias().get(INDICE_TERCERA_CATEGORIA).nombre());
        assertEquals("Servicio inactivo",
                encontradas.categorias().get(INDICE_CUARTA_CATEGORIA).nombre());
        assertTrue(encontradas.categorias().get(INDICE_CUARTA_CATEGORIA).activa());
    }
}
