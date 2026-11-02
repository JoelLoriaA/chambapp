package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoriaServicioRepository extends JpaRepository<CategoriaServicioEntity, UUID> {

    long countByActivaTrue();

    boolean existsByNombreIgnoreCase(String nombre);

    List<CategoriaServicioEntity> findAllByOrderByNombreAsc();
}
