package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequestEntity, UUID> {

    List<ServiceRequestEntity> findAllByClientIdOrderByCreatedAtDesc(UUID clientId);

    Optional<ServiceRequestEntity> findByIdAndClientId(UUID id, UUID clientId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ServiceRequestEntity> findWithLockByIdAndClientId(UUID id, UUID clientId);

    long countByCategoryIdAndStatus(UUID categoryId, RequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ServiceRequestEntity> findWithLockById(UUID id);

    @Query("""
            SELECT r FROM ServiceRequestEntity r
            WHERE r.status = cr.ac.ucr.chambapp.persistence.model.RequestStatus.PENDING
              AND EXISTS (SELECT 1 FROM ProviderProfileEntity pp
                            JOIN pp.categories pc
                            JOIN pp.coverageCantons pk
                           WHERE pp.accountId = :providerId
                             AND pp.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.ACTIVE
                             AND pc = r.category
                             AND pk = r.canton)
              AND NOT EXISTS (SELECT 1 FROM ServiceRequestReplyEntity p
                               WHERE p.request = r AND p.providerId = :providerId)
              AND NOT EXISTS (SELECT 1 FROM ServiceRequestDismissalEntity d
                               WHERE d.request = r AND d.providerId = :providerId)
            ORDER BY r.createdAt DESC
            """)
    List<ServiceRequestEntity> findAvailableForProvider(@Param("providerId") UUID providerId);

    @Query(value = "SELECT nextval('service_request_number_seq')", nativeQuery = true)
    long nextRequestNumber();
}
