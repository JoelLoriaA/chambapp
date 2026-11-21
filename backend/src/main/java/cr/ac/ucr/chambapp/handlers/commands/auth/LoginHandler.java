package cr.ac.ucr.chambapp.handlers.commands.auth;

public interface LoginHandler {

    Result handle(Command command);

    record Command(String email, String password) {
    }

    sealed interface Result {

        record Success(String token) implements Result {
        }

        record InvalidCredentials() implements Result {
        }

        record AccountLocked(long minutesRemaining) implements Result {
        }
    }
}
