package cr.ac.ucr.chambapp.handlers.commands.services.impl;

import cr.ac.ucr.chambapp.handlers.commands.services.UpdateServiceStatusHandler;
import cr.ac.ucr.chambapp.handlers.commands.services.events.ServiceCompletedEvent;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatusHistoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceStatusHistoryRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Optional;

@Component
public class UpdateServiceStatusHandlerImpl implements UpdateServiceStatusHandler {

    private static final String TARGET_STATUS_FIELD = "targetStatus";

    private final ServiceRepository serviceRepository;
    private final ServiceStatusHistoryRepository historyRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UpdateServiceStatusHandlerImpl(ServiceRepository serviceRepository,
                                          ServiceStatusHistoryRepository historyRepository,
                                          ApplicationEventPublisher eventPublisher) {
        this.serviceRepository = serviceRepository;
        this.historyRepository = historyRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        if (command.targetStatus() == null || command.targetStatus().isBlank()) {
            return new Result.MissingField(TARGET_STATUS_FIELD);
        }
        Optional<ServiceEntity> found = serviceRepository.findWithLockById(command.serviceId());
        if (found.isEmpty() || !found.get().isProvidedBy(command.providerId())) {
            return new Result.ServiceNotFound();
        }
        ServiceEntity service = found.get();
        ServiceStatus current = service.getStatus();
        if (current == ServiceStatus.COMPLETED) {
            return new Result.ServiceAlreadyCompleted();
        }
        if (current == ServiceStatus.CANCELLED) {
            return new Result.ServiceCancelled();
        }
        ServiceStatus next = current.nextAllowedStatus();
        if (parse(command.targetStatus()).filter(target -> target == next).isEmpty()) {
            return new Result.InvalidStatusTransition(current.name(), next.name());
        }
        service.advanceTo(next);
        ServiceEntity saved = serviceRepository.saveAndFlush(service);
        historyRepository.save(new ServiceStatusHistoryEntity(saved, current, next, command.providerId()));
        if (next == ServiceStatus.COMPLETED) {
            eventPublisher.publishEvent(new ServiceCompletedEvent(saved.getId(), saved.getRequest().getId(),
                    saved.getClientId(), saved.getProviderId(), saved.getFinalFee()));
        }
        return new Result.Updated(saved.getId(), saved.getRequest().getRequestNumber(), current.name(),
                next.name(), saved.getUpdatedAt());
    }

    private static Optional<ServiceStatus> parse(String value) {
        return Arrays.stream(ServiceStatus.values())
                .filter(status -> status.name().equals(value))
                .findFirst();
    }
}
