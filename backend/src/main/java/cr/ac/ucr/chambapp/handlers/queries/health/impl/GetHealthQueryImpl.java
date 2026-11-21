package cr.ac.ucr.chambapp.handlers.queries.health.impl;

import cr.ac.ucr.chambapp.handlers.queries.health.GetHealthQuery;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetHealthQueryImpl implements GetHealthQuery {

    private final ServiceCategoryRepository repository;

    public GetHealthQueryImpl(ServiceCategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        return new Result.Available(repository.countByActiveTrue());
    }
}
