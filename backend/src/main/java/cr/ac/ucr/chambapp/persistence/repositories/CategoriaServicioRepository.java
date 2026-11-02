package cr.ac.ucr.chambapp.persistence.repositories;

import cr.ac.ucr.chambapp.persistence.model.CategoriaServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface CategoriaServicioRepository extends JpaRepository<CategoriaServicioEntity, UUID> {

    long countByActivaTrue();

    List<CategoriaServicioEntity> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);
}
