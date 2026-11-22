package cr.ac.ucr.chambapp.handlers.commands.categories.impl;

import cr.ac.ucr.chambapp.handlers.commands.categories.CreateServiceCategoryHandler;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class CreateServiceCategoryHandlerImpl implements CreateServiceCategoryHandler {

    private static final int MAX_NAME_LENGTH = 80;
    private static final int MAX_DECIMALS = 2;
    private static final BigDecimal MAX_COMMISSION = BigDecimal.valueOf(100);

    private final ServiceCategoryRepository repository;

    public CreateServiceCategoryHandlerImpl(ServiceCategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        String name = command.name() == null ? null : command.name().strip();
        if (name == null || name.isEmpty()) {
            return new Result.MissingField("name");
        }
        if (command.minFee() == null) {
            return new Result.MissingField("minFee");
        }
        if (command.maxFee() == null) {
            return new Result.MissingField("maxFee");
        }
        if (command.commissionPercentage() == null) {
            return new Result.MissingField("commissionPercentage");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            return new Result.NameTooLong();
        }
        if (hasTooManyDecimals(command.minFee()) || hasTooManyDecimals(command.maxFee())
                || hasTooManyDecimals(command.commissionPercentage())) {
            return new Result.TooManyDecimals();
        }
        if (command.minFee().signum() <= 0) {
            return new Result.InvalidMinFee();
        }
        if (command.maxFee().compareTo(command.minFee()) < 0) {
            return new Result.InvalidFeeRange();
        }
        if (command.commissionPercentage().signum() < 0
                || command.commissionPercentage().compareTo(MAX_COMMISSION) > 0) {
            return new Result.CommissionOutOfRange();
        }
        if (repository.existsByNameIgnoreCase(name)) {
            return new Result.DuplicateName(name);
        }
        ServiceCategoryEntity saved = repository.save(new ServiceCategoryEntity(name, command.minFee(),
                command.maxFee(), command.commissionPercentage()));
        return new Result.Created(saved.getId(), saved.getName(), saved.getMinFee(), saved.getMaxFee(),
                saved.getCommissionPercentage(), saved.isActive());
    }

    private static boolean hasTooManyDecimals(BigDecimal value) {
        return value.stripTrailingZeros().scale() > MAX_DECIMALS;
    }
}
