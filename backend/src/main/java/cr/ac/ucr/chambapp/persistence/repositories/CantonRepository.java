package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CantonRepository extends JpaRepository<CantonEntity, UUID> {

    List<CantonEntity> findAllByOrderByNameAsc();
}
