package cr.ac.ucr.chambapp.handlers.commands.accounts;

import java.util.UUID;

public interface RegisterClientAccountHandler {

    Result handle(Command command);

    record Command(String fullName, String phone, String email, String password) {
    }

    sealed interface Result {

        record Registered(UUID id, String fullName, String phone, String email) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record InvalidEmailFormat() implements Result {
        }

        record InvalidPhoneFormat() implements Result {
        }

        record InvalidPasswordFormat() implements Result {
        }

        record EmailAlreadyInUse() implements Result {
        }

        record PhoneAlreadyInUse() implements Result {
        }
    }
}
