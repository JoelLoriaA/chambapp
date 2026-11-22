package cr.ac.ucr.chambapp.handlers.queries.services.impl;

import cr.ac.ucr.chambapp.handlers.queries.services.GetProviderServicesQuery;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GetProviderServicesQueryImpl implements GetProviderServicesQuery {

    private final ServiceRepository serviceRepository;
    private final UserAccountRepository userAccountRepository;

    public GetProviderServicesQueryImpl(ServiceRepository serviceRepository,
                                        UserAccountRepository userAccountRepository) {
        this.serviceRepository = serviceRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID providerId) {
        List<ServiceEntity> services = serviceRepository.findAllByProviderIdOrderByCreatedAtDesc(providerId);
        Map<UUID, String> emails = userAccountRepository
                .findAllById(services.stream().map(ServiceEntity::getClientId).toList()).stream()
                .collect(Collectors.toMap(UserAccountEntity::getId, UserAccountEntity::getEmail,
                        (first, second) -> first));
        return new Result.Found(services.stream().map(service -> {
            ServiceRequestEntity request = service.getRequest();
            return new ProviderServiceItem(service.getId(), request.getRequestNumber(),
                    request.getCategory().getName(), request.getCanton().getProvince().getName(),
                    request.getCanton().getName(), request.getAddressDetail(), request.getDescription(),
                    emails.getOrDefault(service.getClientId(), ""), service.getFinalFee(),
                    service.getStatus().name(), service.getCreatedAt());
        }).toList());
    }
}
