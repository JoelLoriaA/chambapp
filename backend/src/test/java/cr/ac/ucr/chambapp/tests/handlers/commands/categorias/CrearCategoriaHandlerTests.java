package cr.ac.ucr.chambapp.tests.handlers.commands.categorias;

import cr.ac.ucr.chambapp.handlers.commands.categorias.CrearCategoriaHandler;
import cr.ac.ucr.chambapp.handlers.commands.categorias.impl.CrearCategoriaHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CrearCategoriaHandlerTests {

    private static final BigDecimal TARIFA_MINIMA = new BigDecimal("15000");
    private static final BigDecimal TARIFA_MAXIMA = new BigDecimal("35000");
    private static final BigDecimal COMISION = new BigDecimal("12");

    @Mock
    private CategoriaServicioRepository repository;
    @InjectMocks
    private CrearCategoriaHandlerImpl crearCategoriaHandler;

    @Test
    public void crearCategoriaValidaDebeRegistrarlaActiva() {
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Desatoro de cañerías", TARIFA_MINIMA, TARIFA_MAXIMA, COMISION);
        when(repository.save(any(CategoriaServicioEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        CrearCategoriaHandler.Result.Creada creada =
                assertInstanceOf(CrearCategoriaHandler.Result.Creada.class, result);
        assertEquals("Desatoro de cañerías", creada.nombre());
        assertEquals(TARIFA_MINIMA, creada.tarifaMinima());
        assertEquals(TARIFA_MAXIMA, creada.tarifaMaxima());
        assertEquals(COMISION, creada.porcentajeComision());
        assertEquals(true, creada.activa());
        verify(repository).save(any(CategoriaServicioEntity.class));
    }

    @Test
    public void tarifaMaximaMenorQueMinimaDebeRechazarse() {
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Mudanza local", new BigDecimal("40000"), new BigDecimal("30000"), COMISION);

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        assertInstanceOf(CrearCategoriaHandler.Result.RangoTarifaInvalido.class, result);
        verify(repository, never()).save(any(CategoriaServicioEntity.class));
    }

    @Test
    public void tarifaMinimaCeroDebeRechazarse() {
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Mudanza local", BigDecimal.ZERO, TARIFA_MAXIMA, COMISION);

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        assertInstanceOf(CrearCategoriaHandler.Result.TarifaMinimaInvalida.class, result);
        verify(repository, never()).save(any(CategoriaServicioEntity.class));
    }

    @Test
    public void comisionMayorQueCienDebeRechazarse() {
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Mudanza local", TARIFA_MINIMA, TARIFA_MAXIMA, new BigDecimal("120"));

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        assertInstanceOf(CrearCategoriaHandler.Result.ComisionFueraDeRango.class, result);
        verify(repository, never()).save(any(CategoriaServicioEntity.class));
    }

    @Test
    public void faltaTarifaMaximaDebeRechazarse() {
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Mudanza local", TARIFA_MINIMA, null, COMISION);

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        assertEquals(new CrearCategoriaHandler.Result.DatoFaltante("tarifaMaxima"), result);
        verify(repository, never()).save(any(CategoriaServicioEntity.class));
    }

    @Test
    public void nombreDuplicadoDebeRechazarse() {
        when(repository.existsByNombreIgnoreCase("Flete")).thenReturn(true);
        CrearCategoriaHandler.Command command = new CrearCategoriaHandler.Command(
                "Flete", TARIFA_MINIMA, TARIFA_MAXIMA, COMISION);

        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(command);

        assertEquals(new CrearCategoriaHandler.Result.NombreDuplicado("Flete"), result);
        verify(repository, never()).save(any(CategoriaServicioEntity.class));
    }
}
