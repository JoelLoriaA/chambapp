package cr.ac.ucr.chambapp.tests.handlers.queries.salud;

import cr.ac.ucr.chambapp.handlers.queries.salud.ConsultarSaludQuery;
import cr.ac.ucr.chambapp.handlers.queries.salud.impl.ConsultarSaludQueryImpl;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConsultarSaludQueryTests {

    private static final long CATEGORIAS_INICIALES = 3L;

    @Mock
    private CategoriaServicioRepository repository;
    @InjectMocks
    private ConsultarSaludQueryImpl consultarSaludQuery;

    @Test
    public void consultarSaludDebeInformarLasCategoriasActivas() {
        // Given
        when(repository.countByActivaTrue()).thenReturn(CATEGORIAS_INICIALES);

        // When
        var result = consultarSaludQuery.query();

        // Then
        assertEquals(new ConsultarSaludQuery.Result.Disponible(CATEGORIAS_INICIALES), result);
    }
}
