package cr.ac.ucr.chambapp.handlers.queries.categories.impl;

import cr.ac.ucr.chambapp.handlers.queries.categories.GetServiceCategoriesQuery;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GetServiceCategoriesQueryImpl implements GetServiceCategoriesQuery {

    private final ServiceCategoryRepository repository;
    private final ServiceRequestRepository requestRepository;

    public GetServiceCategoriesQueryImpl(ServiceCategoryRepository repository,
                                         ServiceRequestRepository requestRepository) {
        this.repository = repository;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        return new Result.Found(repository.findAllByOrderByNameAsc().stream()
                .map(entity -> new ServiceCategory(entity.getId(), entity.getName(), entity.getMinFee(),
                        entity.getMaxFee(), entity.getCommissionPercentage(), entity.isActive(),
                        requestRepository.countByCategoryIdAndStatus(entity.getId(), RequestStatus.PENDING)))
                .toList());
    }
}
