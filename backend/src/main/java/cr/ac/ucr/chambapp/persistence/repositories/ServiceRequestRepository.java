package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequestEntity, UUID> {

    List<ServiceRequestEntity> findAllByClientIdOrderByCreatedAtDesc(UUID clientId);

    Optional<ServiceRequestEntity> findByIdAndClientId(UUID id, UUID clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ServiceRequestEntity> findWithLockByIdAndClientId(UUID id, UUID clientId);

    @Query(value = "SELECT nextval('service_request_number_seq')", nativeQuery = true)
    long nextRequestNumber();
}
