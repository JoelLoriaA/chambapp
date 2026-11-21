package cr.ac.ucr.chambapp.handlers.commands.requests.impl;

import cr.ac.ucr.chambapp.handlers.commands.requests.CreateServiceRequestHandler;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class CreateServiceRequestHandlerImpl implements CreateServiceRequestHandler {

    private static final int MAX_ADDRESS_LENGTH = 200;
    private static final int MAX_DESCRIPTION_LENGTH = 500;
    private static final String REQUEST_NUMBER_PREFIX = "SOL-";
    private static final String REQUEST_NUMBER_FORMAT = "%s%04d";

    private final ServiceRequestRepository requestRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final CantonRepository cantonRepository;

    public CreateServiceRequestHandlerImpl(ServiceRequestRepository requestRepository,
                                           ServiceCategoryRepository categoryRepository,
                                           CantonRepository cantonRepository) {
        this.requestRepository = requestRepository;
        this.categoryRepository = categoryRepository;
        this.cantonRepository = cantonRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        if (command.categoryId() == null) {
            return new Result.MissingField("categoryId");
        }
        if (command.cantonId() == null) {
            return new Result.MissingField("cantonId");
        }
        String addressDetail = strip(command.addressDetail());
        if (addressDetail.isEmpty()) {
            return new Result.MissingField("addressDetail");
        }
        String description = strip(command.description());
        if (description.isEmpty()) {
            return new Result.MissingField("description");
        }
        if (addressDetail.length() > MAX_ADDRESS_LENGTH) {
            return new Result.AddressTooLong();
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            return new Result.DescriptionTooLong();
        }
        Optional<ServiceCategoryEntity> category = categoryRepository.findById(command.categoryId())
                .filter(ServiceCategoryEntity::isActive);
        if (category.isEmpty()) {
            return new Result.CategoryUnavailable();
        }
        Optional<CantonEntity> canton = cantonRepository.findById(command.cantonId());
        if (canton.isEmpty()) {
            return new Result.InvalidLocation();
        }
        String requestNumber = String.format(REQUEST_NUMBER_FORMAT, REQUEST_NUMBER_PREFIX,
                requestRepository.nextRequestNumber());
        ServiceRequestEntity saved = requestRepository.save(new ServiceRequestEntity(requestNumber,
                command.clientId(), category.get(), canton.get(), addressDetail, description));
        return new Result.Created(saved.getId(), saved.getRequestNumber(), saved.getCategory().getName(),
                saved.getCanton().getProvince().getName(), saved.getCanton().getName(),
                saved.getAddressDetail(), saved.getDescription(), saved.getStatus().name(),
                saved.getMinFee(), saved.getMaxFee(), saved.getCreatedAt());
    }

    private static String strip(String value) {
        return value == null ? "" : value.strip();
    }
}
