package cr.ac.ucr.chambapp.handlers.queries.requests.impl;

import cr.ac.ucr.chambapp.handlers.queries.requests.GetClientServiceRequestsQuery;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class GetClientServiceRequestsQueryImpl implements GetClientServiceRequestsQuery {

    private final ServiceRequestRepository repository;

    public GetClientServiceRequestsQueryImpl(ServiceRequestRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID clientId) {
        return new Result.Found(repository.findAllByClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(request -> new ServiceRequestItem(request.getId(), request.getRequestNumber(),
                        request.getCategory().getName(), request.getCanton().getProvince().getName(),
                        request.getCanton().getName(), request.getAddressDetail(), request.getDescription(),
                        request.getStatus().name(), request.getMinFee(), request.getMaxFee(),
                        request.getCreatedAt()))
                .toList());
    }
}
