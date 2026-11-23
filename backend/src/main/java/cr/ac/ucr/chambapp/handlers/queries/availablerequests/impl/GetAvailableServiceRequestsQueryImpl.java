package cr.ac.ucr.chambapp.handlers.queries.availablerequests.impl;

import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class GetAvailableServiceRequestsQueryImpl implements GetAvailableServiceRequestsQuery {

    private final ServiceRequestRepository requestRepository;

    public GetAvailableServiceRequestsQueryImpl(ServiceRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID providerId) {
        return new Result.Found(requestRepository.findAvailableForProvider(providerId).stream()
                .map(request -> new AvailableRequestItem(request.getId(), request.getRequestNumber(),
                        request.getCategory().getName(), request.getCanton().getProvince().getName(),
                        request.getCanton().getName(), request.getDescription(), request.getMinFee(),
                        request.getMaxFee(), request.getCreatedAt()))
                .toList());
    }
}
