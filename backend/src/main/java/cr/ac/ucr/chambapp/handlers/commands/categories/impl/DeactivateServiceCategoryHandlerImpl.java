package cr.ac.ucr.chambapp.handlers.commands.categories.impl;

import cr.ac.ucr.chambapp.handlers.commands.categories.DeactivateServiceCategoryHandler;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DeactivateServiceCategoryHandlerImpl implements DeactivateServiceCategoryHandler {

    private final ServiceCategoryRepository categoryRepository;
    private final ServiceRequestRepository requestRepository;

    public DeactivateServiceCategoryHandlerImpl(ServiceCategoryRepository categoryRepository,
                                                ServiceRequestRepository requestRepository) {
        this.categoryRepository = categoryRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        Optional<ServiceCategoryEntity> found = categoryRepository.findById(command.categoryId());
        if (found.isEmpty()) {
            return new Result.NotFound();
        }
        ServiceCategoryEntity category = found.get();
        if (!category.isActive()) {
            return new Result.AlreadyInactive();
        }
        category.deactivate();
        ServiceCategoryEntity saved = categoryRepository.save(category);
        return new Result.Deactivated(saved.getId(), saved.getName(), saved.getMinFee(), saved.getMaxFee(),
                saved.getCommissionPercentage(), saved.isActive(),
                requestRepository.countByCategoryIdAndStatus(saved.getId(), RequestStatus.PENDING));
    }
}
