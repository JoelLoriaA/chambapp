package cr.ac.ucr.chambapp.handlers.queries.locations;

import java.util.List;
import java.util.UUID;

public interface GetProvincesQuery {

    Result query();

    sealed interface Result {

        record Found(List<Province> provinces) implements Result {
        }
    }

    record Province(UUID id, String name, List<Canton> cantons) {
    }

    record Canton(UUID id, String name) {
    }
}
