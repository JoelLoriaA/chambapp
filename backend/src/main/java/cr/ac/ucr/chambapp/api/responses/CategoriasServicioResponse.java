package cr.ac.ucr.chambapp.api.responses;

import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;

import java.util.List;

public record CategoriasServicioResponse(List<CategoriaServicioResponse> categorias) {

    public static CategoriasServicioResponse from(ConsultarCategoriasServicioQuery.Result result) {
        return new CategoriasServicioResponse(result.categorias().stream()
                .map(CategoriaServicioResponse::from)
                .toList());
    }
}
