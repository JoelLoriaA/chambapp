package cr.ac.ucr.chambapp.handlers.commands.services.impl;

import cr.ac.ucr.chambapp.handlers.commands.services.HireProviderHandler;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class HireProviderHandlerImpl implements HireProviderHandler {

    private static final String REPLY_ID_FIELD = "replyId";

    private final ServiceRequestRepository requestRepository;
    private final ServiceRequestReplyRepository replyRepository;
    private final ServiceRepository serviceRepository;
    private final UserAccountRepository userAccountRepository;

    public HireProviderHandlerImpl(ServiceRequestRepository requestRepository,
                                   ServiceRequestReplyRepository replyRepository,
                                   ServiceRepository serviceRepository,
                                   UserAccountRepository userAccountRepository) {
        this.requestRepository = requestRepository;
        this.replyRepository = replyRepository;
        this.serviceRepository = serviceRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        if (command.replyId() == null) {
            return new Result.MissingField(REPLY_ID_FIELD);
        }
        Optional<ServiceRequestEntity> foundRequest = requestRepository
                .findWithLockByIdAndClientId(command.requestId(), command.clientId());
        if (foundRequest.isEmpty()) {
            return new Result.RequestNotFound();
        }
        ServiceRequestEntity request = foundRequest.get();
        if (request.isHired()) {
            return new Result.AlreadyHired();
        }
        if (!request.isPending()) {
            return new Result.NotHireable();
        }
        Optional<ServiceRequestReplyEntity> foundReply = replyRepository
                .findByIdAndRequestId(command.replyId(), command.requestId());
        if (foundReply.isEmpty() || !foundReply.get().isPending()) {
            return new Result.ReplyNotAvailable();
        }
        ServiceRequestReplyEntity chosen = foundReply.get();
        chosen.accept();
        for (ServiceRequestReplyEntity other : replyRepository.findAllByRequestId(command.requestId())) {
            if (other.isPending()) {
                other.discard();
            }
        }
        request.hire();
        requestRepository.save(request);
        ServiceEntity saved = serviceRepository.save(new ServiceEntity(request, command.clientId(),
                chosen.getProviderId(), chosen.getProposedFee()));
        String providerEmail = userAccountRepository.findById(chosen.getProviderId())
                .orElseThrow(() -> new IllegalStateException("The provider account of the reply does not exist"))
                .getEmail();
        return new Result.Hired(saved.getId(), request.getId(), request.getRequestNumber(),
                request.getCategory().getName(), request.getCanton().getProvince().getName(),
                request.getCanton().getName(), providerEmail, saved.getFinalFee(), saved.getStatus().name(),
                saved.getCreatedAt());
    }
}
