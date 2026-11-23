package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfileEntity, UUID> {

    boolean existsByIdentificationNumber(String identificationNumber);

    Optional<ProviderProfileEntity> findByAccountId(UUID accountId);

    // The decision locks the row before checking the status, so two Administrators cannot decide twice.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProviderProfileEntity> findWithLockById(UUID id);

    // The pending list of CU-10 in one query: categories and cantons come with it, oldest first.
    @Query("""
           SELECT p FROM ProviderProfileEntity p
             JOIN FETCH p.categories
             JOIN FETCH p.coverageCantons
           WHERE p.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.PENDING_VERIFICATION
           ORDER BY p.createdAt ASC, p.id ASC
           """)
    List<ProviderProfileEntity> findPendingForVerification();


    // The matching rule of RF-03 for ONE request, used by detail, reply and dismiss of CU-03.
    @Query("""
           SELECT COUNT(p) > 0 FROM ProviderProfileEntity p
             JOIN p.categories c
             JOIN p.coverageCantons k
           WHERE p.accountId = :providerId
             AND p.status = cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus.ACTIVE
             AND c.id = :categoryId
             AND k.id = :cantonId
           """)
    boolean providerMatchesRequest(@Param("providerId") UUID providerId,
                                   @Param("categoryId") UUID categoryId,
                                   @Param("cantonId") UUID cantonId);
}
