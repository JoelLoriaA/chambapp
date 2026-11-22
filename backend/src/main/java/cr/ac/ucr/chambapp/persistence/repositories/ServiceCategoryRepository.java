package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategoryEntity, UUID> {

    long countByActiveTrue();

    boolean existsByNameIgnoreCase(String name);

    List<ServiceCategoryEntity> findAllByOrderByNameAsc();

    List<ServiceCategoryEntity> findAllByActiveTrueOrderByNameAsc();
}
