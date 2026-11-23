package cr.ac.ucr.chambapp.handlers.commands.dismissals.impl;

import cr.ac.ucr.chambapp.handlers.commands.dismissals.DismissRequestHandler;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestDismissalEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestDismissalRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DismissRequestHandlerImpl implements DismissRequestHandler {

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestReplyRepository replyRepository;
    private final ServiceRequestDismissalRepository dismissalRepository;
    private final ProviderProfileRepository profileRepository;

    public DismissRequestHandlerImpl(ServiceRequestRepository requestRepository,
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
        Optional<ServiceRequestEntity> foundRequest = requestRepository.findWithLockById(command.requestId());
        if (foundRequest.isEmpty()) {
            return new Result.RequestNotFound();
        }
        ServiceRequestEntity request = foundRequest.get();
        if (replyRepository.findByRequestIdAndProviderId(command.requestId(), command.providerId()).isPresent()) {
            return new Result.AlreadyReplied();
        }
        if (!request.isPending()
                || !profileRepository.providerMatchesRequest(command.providerId(), request.getCategory().getId(),
                request.getCanton().getId())) {
            return new Result.NotAvailable();
        }
        if (!dismissalRepository.existsByRequestIdAndProviderId(command.requestId(), command.providerId())) {
            dismissalRepository.save(new ServiceRequestDismissalEntity(request, command.providerId()));
        }
        return new Result.Dismissed();
    }
}
