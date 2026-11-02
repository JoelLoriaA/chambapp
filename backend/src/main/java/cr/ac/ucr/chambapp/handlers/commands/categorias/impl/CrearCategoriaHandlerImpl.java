package cr.ac.ucr.chambapp.handlers.commands.categorias.impl;

import cr.ac.ucr.chambapp.handlers.commands.categorias.CrearCategoriaHandler;
import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class CrearCategoriaHandlerImpl implements CrearCategoriaHandler {

    private static final BigDecimal CERO = BigDecimal.ZERO;
    private static final BigDecimal COMISION_MAXIMA = BigDecimal.valueOf(100);

    private final CategoriaServicioRepository repository;

    public CrearCategoriaHandlerImpl(CategoriaServicioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        String nombre = command.nombre() == null ? null : command.nombre().strip();
        if (nombre == null || nombre.isEmpty()) {
            return new Result.DatoFaltante("nombre");
        }
        if (command.tarifaMinima() == null) {
            return new Result.DatoFaltante("tarifaMinima");
        }
        if (command.tarifaMaxima() == null) {
            return new Result.DatoFaltante("tarifaMaxima");
        }
        if (command.porcentajeComision() == null) {
            return new Result.DatoFaltante("porcentajeComision");
        }
        if (command.tarifaMinima().compareTo(CERO) <= 0) {
            return new Result.TarifaMinimaInvalida();
        }
        if (command.tarifaMaxima().compareTo(command.tarifaMinima()) < 0) {
            return new Result.RangoTarifaInvalido();
        }
        if (command.porcentajeComision().compareTo(CERO) < 0
                || command.porcentajeComision().compareTo(COMISION_MAXIMA) > 0) {
            return new Result.ComisionFueraDeRango();
        }
        if (repository.existsByNombreIgnoreCase(nombre)) {
            return new Result.NombreDuplicado(nombre);
        }

        CategoriaServicioEntity categoria = repository.save(new CategoriaServicioEntity(
                nombre,
                command.tarifaMinima(),
                command.tarifaMaxima(),
                command.porcentajeComision()
        ));
        return new Result.Creada(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getTarifaMinima(),
                categoria.getTarifaMaxima(),
                categoria.getPorcentajeComision(),
                categoria.isActiva()
        );
    }
}
