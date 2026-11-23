package cr.ac.ucr.chambapp.handlers.commands.providers;

import java.util.List;
import java.util.UUID;

public interface RegisterServiceProviderHandler {

    Result handle(Command command);

    record Command(String fullName, String identificationNumber, String phone, String email,
                   String password, String bankAccountIban,
                   List<UUID> categoryIds, List<UUID> cantonIds) {
    }

    sealed interface Result {

        record Registered(UUID accountId, UUID profileId, String fullName, String phone, String email,
                          String bankAccountLast4, String status) implements Result {
        }

        record MissingField(String field) implements Result {
        }

        record InvalidPasswordFormat() implements Result {
        }

        record InvalidPhoneFormat() implements Result {
        }

        record InvalidEmailFormat() implements Result {
        }

        record InvalidIdentificationFormat() implements Result {
        }

        record InvalidIbanFormat() implements Result {
        }

        record CategoryNotAvailable() implements Result {
        }

        record InvalidLocation() implements Result {
        }

        record EmailAlreadyInUse() implements Result {
        }

        record PhoneAlreadyInUse() implements Result {
        }

        record IdentificationAlreadyInUse() implements Result {
        }
    }
}
