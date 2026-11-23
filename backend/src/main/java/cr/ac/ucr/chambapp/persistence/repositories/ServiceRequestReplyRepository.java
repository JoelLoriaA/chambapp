package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ReplyStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRequestReplyRepository extends JpaRepository<ServiceRequestReplyEntity, UUID> {

    List<ServiceRequestReplyEntity> findAllByRequestIdAndStatusOrderByCreatedAtAsc(UUID requestId,
                                                                                   ReplyStatus status);

    List<ServiceRequestReplyEntity> findAllByRequestId(UUID requestId);

    Optional<ServiceRequestReplyEntity> findByIdAndRequestId(UUID id, UUID requestId);

    Optional<ServiceRequestReplyEntity> findByRequestIdAndProviderId(UUID requestId, UUID providerId);
}
