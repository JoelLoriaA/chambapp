package cr.ac.ucr.chambapp.handlers.queries.availablerequests.impl;

import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestQuery;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery.AvailableRequestItem;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestDismissalRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class GetAvailableServiceRequestQueryImpl implements GetAvailableServiceRequestQuery {

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestReplyRepository replyRepository;
    private final ServiceRequestDismissalRepository dismissalRepository;
    private final ProviderProfileRepository profileRepository;

    public GetAvailableServiceRequestQueryImpl(ServiceRequestRepository requestRepository,
                                               ServiceRequestReplyRepository replyRepository,
                                               ServiceRequestDismissalRepository dismissalRepository,
                                               ProviderProfileRepository profileRepository) {
        this.requestRepository = requestRepository;
        this.replyRepository = replyRepository;
        this.dismissalRepository = dismissalRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID providerId, UUID requestId) {
        Optional<ServiceRequestEntity> found = requestRepository.findById(requestId);
        if (found.isEmpty()) {
            return new Result.RequestNotFound();
        }
        ServiceRequestEntity request = found.get();
        Optional<ServiceRequestReplyEntity> reply = replyRepository
                .findByRequestIdAndProviderId(requestId, providerId);
        if (reply.isPresent()) {
            ServiceRequestReplyEntity existing = reply.get();
            return new Result.AlreadyReplied(toItem(request), new ReplyItem(existing.getId(),
                    existing.getProposedFee(), existing.getStatus().name(), existing.getCreatedAt()));
        }
        if (!request.isPending()
                || dismissalRepository.existsByRequestIdAndProviderId(requestId, providerId)
                || !profileRepository.providerMatchesRequest(providerId, request.getCategory().getId(),
                request.getCanton().getId())) {
            return new Result.NotAvailable();
        }
        return new Result.Available(toItem(request));
    }

    private AvailableRequestItem toItem(ServiceRequestEntity request) {
        return new AvailableRequestItem(request.getId(), request.getRequestNumber(),
                request.getCategory().getName(), request.getCanton().getProvince().getName(),
                request.getCanton().getName(), request.getDescription(), request.getMinFee(),
                request.getMaxFee(), request.getCreatedAt());
    }
}
