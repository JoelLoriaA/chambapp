package cr.ac.ucr.chambapp.handlers.queries.services.impl;

import cr.ac.ucr.chambapp.handlers.queries.services.GetServiceTrackingQuery;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatus;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GetServiceTrackingQueryImpl implements GetServiceTrackingQuery {

    private final ServiceRepository serviceRepository;
    private final UserAccountRepository userAccountRepository;

    public GetServiceTrackingQueryImpl(ServiceRepository serviceRepository,
                                       UserAccountRepository userAccountRepository) {
        this.serviceRepository = serviceRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(Query query) {
        Optional<ServiceEntity> found = serviceRepository.findById(query.serviceId());
        if (found.isEmpty()) {
            return new Result.ServiceNotFound();
        }
        ServiceEntity service = found.get();
        boolean isProvider = service.isProvidedBy(query.accountId());
        if (!isProvider && !service.isOwnedBy(query.accountId())) {
            return new Result.ServiceNotFound();
        }
        Map<UUID, String> emails = userAccountRepository
                .findAllById(List.of(service.getClientId(), service.getProviderId())).stream()
                .collect(Collectors.toMap(UserAccountEntity::getId, UserAccountEntity::getEmail,
                        (first, second) -> first));
        ServiceRequestEntity request = service.getRequest();
        ServiceStatus next = service.getStatus().nextAllowedStatus();
        return new Result.Found(new ServiceTrackingDetails(service.getId(), request.getRequestNumber(),
                request.getCategory().getName(), request.getCanton().getProvince().getName(),
                request.getCanton().getName(), service.getFinalFee(), service.getStatus().name(),
                next == null ? null : next.name(),
                isProvider ? emails.getOrDefault(service.getClientId(), "") : null,
                emails.getOrDefault(service.getProviderId(), ""),
                isProvider ? request.getAddressDetail() : null,
                service.getCreatedAt(), service.getUpdatedAt()));
    }
}
