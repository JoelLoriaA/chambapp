package cr.ac.ucr.chambapp.handlers.queries.salud.impl;

import cr.ac.ucr.chambapp.handlers.queries.salud.ConsultarSaludQuery;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConsultarSaludQueryImpl implements ConsultarSaludQuery {

    private final CategoriaServicioRepository repository;

    public ConsultarSaludQueryImpl(CategoriaServicioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        return new Result.Disponible(repository.countByActivaTrue());
    }
}
