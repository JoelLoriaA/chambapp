package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.CrearCategoriaRequest;
import cr.ac.ucr.chambapp.api.responses.CategoriaResponse;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.categorias.CrearCategoriaHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/private/admin/categorias")
public class CrearCategoriaController {

    private final CrearCategoriaHandler crearCategoriaHandler;

    public CrearCategoriaController(CrearCategoriaHandler crearCategoriaHandler) {
        this.crearCategoriaHandler = crearCategoriaHandler;
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody CrearCategoriaRequest request) {
        CrearCategoriaHandler.Result result = crearCategoriaHandler.handle(new CrearCategoriaHandler.Command(
                request.nombre(),
                request.tarifaMinima(),
                request.tarifaMaxima(),
                request.porcentajeComision()
        ));
        return switch (result) {
            case CrearCategoriaHandler.Result.Creada creada -> ResponseEntity.ok(toResponse(creada));
            case CrearCategoriaHandler.Result.DatoFaltante faltante -> ResponseEntity.badRequest().body(
                    ErrorResponse.of(ErrorCode.CAMPOS_REQUERIDOS,
                            SessionContextHolder.getSession().correlationId(), faltante.campo()));
            case CrearCategoriaHandler.Result.TarifaMinimaInvalida ignored -> ResponseEntity.badRequest().body(
                    ErrorResponse.of(ErrorCode.TARIFA_MINIMA_INVALIDA,
                            SessionContextHolder.getSession().correlationId()));
            case CrearCategoriaHandler.Result.RangoTarifaInvalido ignored -> ResponseEntity.badRequest().body(
                    ErrorResponse.of(ErrorCode.RANGO_TARIFA_INVALIDO,
                            SessionContextHolder.getSession().correlationId()));
            case CrearCategoriaHandler.Result.ComisionFueraDeRango ignored -> ResponseEntity.badRequest().body(
                    ErrorResponse.of(ErrorCode.COMISION_FUERA_DE_RANGO,
                            SessionContextHolder.getSession().correlationId()));
            case CrearCategoriaHandler.Result.NombreDuplicado duplicado -> ResponseEntity.badRequest().body(
                    ErrorResponse.of(ErrorCode.CATEGORIA_DUPLICADA,
                            SessionContextHolder.getSession().correlationId(), duplicado.nombre()));
        };
    }

    private CategoriaResponse toResponse(CrearCategoriaHandler.Result.Creada creada) {
        return new CategoriaResponse(
                creada.id(),
                creada.nombre(),
                creada.tarifaMinima(),
                creada.tarifaMaxima(),
                creada.porcentajeComision(),
                creada.activa()
        );
    }
}
