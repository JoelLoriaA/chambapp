package cr.ac.ucr.chambapp.handlers.queries.categorias.impl;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;
import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConsultarCategoriasServicioQueryImpl implements ConsultarCategoriasServicioQuery {

    private final CategoriaServicioRepository repository;

    public ConsultarCategoriasServicioQueryImpl(CategoriaServicioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        return new Result(repository.findAllByOrderByNombreAsc().stream()
                .map(this::toCategoria)
                .toList());
    }

    private Categoria toCategoria(CategoriaServicioEntity entity) {
        return new Categoria(entity.getId(), entity.getNombre(), entity.getTarifaMinima(),
                entity.getTarifaMaxima(), entity.getPorcentajeComision(), entity.isActiva());
    }
}
