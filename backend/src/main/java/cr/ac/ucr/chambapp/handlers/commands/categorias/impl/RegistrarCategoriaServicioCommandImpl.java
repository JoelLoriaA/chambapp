package cr.ac.ucr.chambapp.handlers.commands.categorias.impl;

import cr.ac.ucr.chambapp.exception.BusinessException;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.categorias.RegistrarCategoriaServicioCommand;
import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;
import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class RegistrarCategoriaServicioCommandImpl implements RegistrarCategoriaServicioCommand {

    private static final BigDecimal MAX_COMMISSION = BigDecimal.valueOf(100);

    private final CategoriaServicioRepository repository;

    public RegistrarCategoriaServicioCommandImpl(CategoriaServicioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public ConsultarCategoriasServicioQuery.Categoria execute(String nombre, BigDecimal tarifaMinima,
                                                               BigDecimal tarifaMaxima,
                                                               BigDecimal porcentajeComision) {
        validar(nombre, tarifaMinima, tarifaMaxima, porcentajeComision);
        if (repository.existsByNombre(nombre.trim())) {
            throw new BusinessException(ErrorCode.CATEGORIA_NOMBRE_DUPLICADO, nombre.trim());
        }

        CategoriaServicioEntity entity = repository.save(
                new CategoriaServicioEntity(nombre.trim(), tarifaMinima, tarifaMaxima, porcentajeComision));
        return new ConsultarCategoriasServicioQuery.Categoria(entity.getId(), entity.getNombre(),
                entity.getTarifaMinima(), entity.getTarifaMaxima(), entity.getPorcentajeComision(),
                entity.isActiva());
    }

    private void validar(String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                         BigDecimal porcentajeComision) {
        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(ErrorCode.CATEGORIA_NOMBRE_REQUERIDO);
        }
        if (tarifaMinima == null) {
            throw new BusinessException(ErrorCode.CATEGORIA_TARIFA_MINIMA_REQUERIDA);
        }
        if (tarifaMinima.signum() <= 0) {
            throw new BusinessException(ErrorCode.CATEGORIA_TARIFA_MINIMA_INVALIDA);
        }
        if (tarifaMaxima == null) {
            throw new BusinessException(ErrorCode.CATEGORIA_TARIFA_MAXIMA_REQUERIDA);
        }
        if (tarifaMaxima.compareTo(tarifaMinima) < 0) {
            throw new BusinessException(ErrorCode.CATEGORIA_TARIFA_MAXIMA_INVALIDA);
        }
        if (porcentajeComision == null) {
            throw new BusinessException(ErrorCode.CATEGORIA_COMISION_REQUERIDA);
        }
        if (porcentajeComision.compareTo(BigDecimal.ZERO) < 0
                || porcentajeComision.compareTo(MAX_COMMISSION) > 0) {
            throw new BusinessException(ErrorCode.CATEGORIA_COMISION_INVALIDA);
        }
    }
}
