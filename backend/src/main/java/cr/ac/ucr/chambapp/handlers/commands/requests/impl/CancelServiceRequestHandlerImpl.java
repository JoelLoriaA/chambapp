package cr.ac.ucr.chambapp.handlers.commands.requests.impl;

import cr.ac.ucr.chambapp.handlers.commands.requests.CancelServiceRequestHandler;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class CancelServiceRequestHandlerImpl implements CancelServiceRequestHandler {

    private final ServiceRequestRepository repository;

    public CancelServiceRequestHandlerImpl(ServiceRequestRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        Optional<ServiceRequestEntity> found = repository.findByIdAndClientId(command.requestId(),
                command.clientId());
        if (found.isEmpty()) {
            return new Result.NotFound();
        }
        ServiceRequestEntity request = found.get();
        if (!request.isPending()) {
            return new Result.NotCancellable();
        }
        request.cancel();
        ServiceRequestEntity saved = repository.save(request);
        return new Result.Cancelled(saved.getId(), saved.getRequestNumber(), saved.getCategory().getName(),
                saved.getCanton().getProvince().getName(), saved.getCanton().getName(),
                saved.getAddressDetail(), saved.getDescription(), saved.getStatus().name(),
                saved.getMinFee(), saved.getMaxFee(), saved.getCreatedAt());
    }
}
