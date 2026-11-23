package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfileEntity, UUID> {

    boolean existsByIdentificationNumber(String identificationNumber);

    Optional<ProviderProfileEntity> findByAccountId(UUID accountId);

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
