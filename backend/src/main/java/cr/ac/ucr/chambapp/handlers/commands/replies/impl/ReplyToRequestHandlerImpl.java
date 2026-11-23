package cr.ac.ucr.chambapp.handlers.commands.replies.impl;

import cr.ac.ucr.chambapp.handlers.commands.replies.ReplyToRequestHandler;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestDismissalRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class ReplyToRequestHandlerImpl implements ReplyToRequestHandler {

    private static final String PROPOSED_FEE_FIELD = "proposedFee";

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestReplyRepository replyRepository;
    private final ServiceRequestDismissalRepository dismissalRepository;
    private final ProviderProfileRepository profileRepository;

    public ReplyToRequestHandlerImpl(ServiceRequestRepository requestRepository,
                                     ServiceRequestReplyRepository replyRepository,
                                     ServiceRequestDismissalRepository dismissalRepository,
                                     ProviderProfileRepository profileRepository) {
        this.requestRepository = requestRepository;
        this.replyRepository = replyRepository;
        this.dismissalRepository = dismissalRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        BigDecimal fee = command.proposedFee();
        if (fee == null) {
            return new Result.MissingField(PROPOSED_FEE_FIELD);
        }
        if (fee.stripTrailingZeros().scale() > 0) {
            return new Result.FeeNotWholeAmount();
        }
        Optional<ServiceRequestEntity> foundRequest = requestRepository.findWithLockById(command.requestId());
        if (foundRequest.isEmpty()) {
            return new Result.RequestNotFound();
        }
        ServiceRequestEntity request = foundRequest.get();
        if (replyRepository.findByRequestIdAndProviderId(command.requestId(), command.providerId()).isPresent()) {
            return new Result.AlreadyReplied();
        }
        if (!request.isPending()
                || dismissalRepository.existsByRequestIdAndProviderId(command.requestId(), command.providerId())
                || !profileRepository.providerMatchesRequest(command.providerId(), request.getCategory().getId(),
                request.getCanton().getId())) {
            return new Result.NotAvailable();
        }
        if (fee.compareTo(request.getMinFee()) < 0 || fee.compareTo(request.getMaxFee()) > 0) {
            return new Result.FeeOutOfRange(request.getMinFee(), request.getMaxFee());
        }
        ServiceRequestReplyEntity saved = replyRepository
                .save(new ServiceRequestReplyEntity(request, command.providerId(), fee));
        return new Result.Replied(saved.getId(), request.getId(), saved.getProposedFee(),
                saved.getStatus().name(), saved.getCreatedAt());
    }
}
