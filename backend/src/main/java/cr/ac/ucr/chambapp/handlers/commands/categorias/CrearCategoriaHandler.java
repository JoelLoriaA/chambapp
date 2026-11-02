package cr.ac.ucr.chambapp.handlers.commands.categorias;

import java.math.BigDecimal;
import java.util.UUID;

public interface CrearCategoriaHandler {

    Result handle(Command command);

    record Command(String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                   BigDecimal porcentajeComision) {
    }

    sealed interface Result {
        record Creada(UUID id, String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                      BigDecimal porcentajeComision, boolean activa) implements Result {
        }

        record DatoFaltante(String campo) implements Result {
        }

        record TarifaMinimaInvalida() implements Result {
        }

        record RangoTarifaInvalido() implements Result {
        }

        record ComisionFueraDeRango() implements Result {
        }

        record NombreDuplicado(String nombre) implements Result {
        }
    }
}
