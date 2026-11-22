package cr.ac.ucr.chambapp.handlers.queries.replies.impl;

import cr.ac.ucr.chambapp.handlers.queries.replies.GetServiceRequestRepliesQuery;
import cr.ac.ucr.chambapp.persistence.model.ReplyStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GetServiceRequestRepliesQueryImpl implements GetServiceRequestRepliesQuery {

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestReplyRepository replyRepository;
    private final UserAccountRepository userAccountRepository;

    public GetServiceRequestRepliesQueryImpl(ServiceRequestRepository requestRepository,
                                             ServiceRequestReplyRepository replyRepository,
                                             UserAccountRepository userAccountRepository) {
        this.requestRepository = requestRepository;
        this.replyRepository = replyRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query(UUID clientId, UUID requestId) {
        Optional<ServiceRequestEntity> found = requestRepository.findByIdAndClientId(requestId, clientId);
        if (found.isEmpty()) {
            return new Result.RequestNotFound();
        }
        ServiceRequestEntity request = found.get();
        List<ServiceRequestReplyEntity> replies = replyRepository
                .findAllByRequestIdAndStatusOrderByCreatedAtAsc(requestId, ReplyStatus.PENDING);
        Map<UUID, String> emails = userAccountRepository
                .findAllById(replies.stream().map(ServiceRequestReplyEntity::getProviderId).toList()).stream()
                .collect(Collectors.toMap(UserAccountEntity::getId, UserAccountEntity::getEmail,
                        (first, second) -> first));
        return new Result.Found(request.getStatus().name(), request.getMinFee(), request.getMaxFee(),
                replies.stream()
                        .map(reply -> new ReplyItem(reply.getId(),
                                emails.getOrDefault(reply.getProviderId(), ""), reply.getProposedFee(),
                                reply.getCreatedAt()))
                        .toList());
    }
}
