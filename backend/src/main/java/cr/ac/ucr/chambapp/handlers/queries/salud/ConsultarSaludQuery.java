package cr.ac.ucr.chambapp.handlers.queries.salud;

public interface ConsultarSaludQuery {

    Result query();

    sealed interface Result {
        record Disponible(long categoriasActivas) implements Result {
        }
    }
}
