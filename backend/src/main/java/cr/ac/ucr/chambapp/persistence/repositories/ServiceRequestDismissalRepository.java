package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceRequestDismissalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ServiceRequestDismissalRepository extends JpaRepository<ServiceRequestDismissalEntity, UUID> {

    boolean existsByRequestIdAndProviderId(UUID requestId, UUID providerId);
}
