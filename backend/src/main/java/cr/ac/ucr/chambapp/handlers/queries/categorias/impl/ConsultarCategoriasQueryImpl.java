package cr.ac.ucr.chambapp.handlers.queries.categorias.impl;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasQuery;
import cr.ac.ucr.chambapp.persistence.repositories.CategoriaServicioRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ConsultarCategoriasQueryImpl implements ConsultarCategoriasQuery {

    private final CategoriaServicioRepository repository;

    public ConsultarCategoriasQueryImpl(CategoriaServicioRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Result query() {
        List<Categoria> categorias = repository.findAllByOrderByNombreAsc().stream()
                .map(categoria -> new Categoria(
                        categoria.getId(),
                        categoria.getNombre(),
                        categoria.getTarifaMinima(),
                        categoria.getTarifaMaxima(),
                        categoria.getPorcentajeComision(),
                        categoria.isActiva()
                ))
                .toList();
        return new Result.Encontradas(categorias);
    }
}
