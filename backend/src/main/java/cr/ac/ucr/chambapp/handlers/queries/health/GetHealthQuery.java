package cr.ac.ucr.chambapp.handlers.queries.health;

public interface GetHealthQuery {

    Result query();

    sealed interface Result {
        record Available(long activeCategories) implements Result {
        }
    }
}
