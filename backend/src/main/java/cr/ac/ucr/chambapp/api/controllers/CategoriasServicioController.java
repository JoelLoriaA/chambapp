package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.RegistrarCategoriaServicioRequest;
import cr.ac.ucr.chambapp.api.responses.CategoriaServicioResponse;
import cr.ac.ucr.chambapp.api.responses.CategoriasServicioResponse;
import cr.ac.ucr.chambapp.handlers.commands.categorias.RegistrarCategoriaServicioCommand;
import cr.ac.ucr.chambapp.handlers.queries.categorias.ConsultarCategoriasServicioQuery;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CategoriasServicioController {

    private final ConsultarCategoriasServicioQuery consultarCategorias;
    private final RegistrarCategoriaServicioCommand registrarCategoria;

    public CategoriasServicioController(ConsultarCategoriasServicioQuery consultarCategorias,
                                        RegistrarCategoriaServicioCommand registrarCategoria) {
        this.consultarCategorias = consultarCategorias;
        this.registrarCategoria = registrarCategoria;
    }

    @GetMapping({"/public/categorias-servicio", "/private/admin/categorias-servicio"})
    public ResponseEntity<CategoriasServicioResponse> listar() {
        return ResponseEntity.ok(CategoriasServicioResponse.from(consultarCategorias.query()));
    }

    @PostMapping("/private/admin/categorias-servicio")
    public ResponseEntity<CategoriaServicioResponse> registrar(
            @RequestBody RegistrarCategoriaServicioRequest request) {
        var categoria = registrarCategoria.execute(request.nombre(), request.tarifaMinima(),
                request.tarifaMaxima(), request.porcentajeComision());
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoriaServicioResponse.from(categoria));
    }
}
