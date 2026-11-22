package cr.ac.ucr.chambapp.handlers.queries.categories.impl;

import cr.ac.ucr.chambapp.handlers.queries.categories.GetServiceCategoriesQuery;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetServiceCategoriesQueryImpl implements GetServiceCategoriesQuery {

    private final ServiceCategoryRepository repository;

    public GetServiceCategoriesQueryImpl(ServiceCategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        return new Result.Found(repository.findAllByOrderByNameAsc().stream()
                .map(entity -> new ServiceCategory(entity.getId(), entity.getName(), entity.getMinFee(),
                        entity.getMaxFee(), entity.getCommissionPercentage(), entity.isActive()))
                .toList());
    }
}
