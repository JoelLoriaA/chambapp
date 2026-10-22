package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.responses.SaludResponse;
import cr.ac.ucr.chambapp.handlers.queries.salud.ConsultarSaludQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/public/salud")
public class SaludController {

    private final ConsultarSaludQuery consultarSaludQuery;

    public SaludController(ConsultarSaludQuery consultarSaludQuery) {
        this.consultarSaludQuery = consultarSaludQuery;
    }

    @GetMapping
    public ResponseEntity<SaludResponse> consultar() {
        return switch (consultarSaludQuery.query()) {
            case ConsultarSaludQuery.Result.Disponible disponible -> ResponseEntity.ok(
                    new SaludResponse("OK", disponible.categoriasActivas(), OffsetDateTime.now()));
        };
    }
}
