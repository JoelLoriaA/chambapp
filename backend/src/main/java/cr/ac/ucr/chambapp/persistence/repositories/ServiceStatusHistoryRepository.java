package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceStatusHistoryRepository extends JpaRepository<ServiceStatusHistoryEntity, UUID> {

    List<ServiceStatusHistoryEntity> findAllByServiceIdOrderByCreatedAtAsc(UUID serviceId);
}
