package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.CategoriaResponse;
import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/private/admin/categorias")
public class CategoriaQueriesController {

    private final ConsultarCategoriasQuery consultarCategoriasQuery;

    public CategoriaQueriesController(ConsultarCategoriasQuery consultarCategoriasQuery) {
        this.consultarCategoriasQuery = consultarCategoriasQuery;
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> consultar() {
        return switch (consultarCategoriasQuery.query()) {
            case ConsultarCategoriasQuery.Result.Encontradas encontradas -> ResponseEntity.ok(
                    encontradas.categorias().stream()
                            .map(categoria -> new CategoriaResponse(
                                    categoria.id(),
                                    categoria.nombre(),
                                    categoria.tarifaMinima(),
                                    categoria.tarifaMaxima(),
                                    categoria.porcentajeComision(),
                                    categoria.activa()
                            ))
                            .toList()
            );
        };
    }
}
