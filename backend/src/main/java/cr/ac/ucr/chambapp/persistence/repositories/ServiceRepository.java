package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<ServiceEntity, UUID> {

    List<ServiceEntity> findAllByClientIdOrderByCreatedAtDesc(UUID clientId);

    List<ServiceEntity> findAllByProviderIdOrderByCreatedAtDesc(UUID providerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ServiceEntity> findWithLockById(UUID id);
}
