package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.RegisterServiceProviderRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.RegisterServiceProviderResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.providers.RegisterServiceProviderHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/auth")
public class RegisterServiceProviderController {

    private final RegisterServiceProviderHandler handler;

    public RegisterServiceProviderController(RegisterServiceProviderHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/register/service-provider")
    public ResponseEntity<Object> register(@RequestBody RegisterServiceProviderRequest request) {
        var result = handler.handle(new RegisterServiceProviderHandler.Command(
                request.fullName(),
                request.identificationNumber(),
                request.phone(),
                request.email(),
                request.password(),
                request.bankAccountIban(),
                request.categoryIds(),
                request.cantonIds()));

        return switch (result) {
            case RegisterServiceProviderHandler.Result.Registered registered ->
                    ResponseEntity.status(HttpStatus.CREATED)
                            .<Object>body(new RegisterServiceProviderResponse(
                                    registered.accountId(),
                                    registered.fullName(),
                                    registered.phone(),
                                    registered.email(),
                                    registered.bankAccountLast4(),
                                    registered.status()));
            case RegisterServiceProviderHandler.Result.MissingField missingField ->
                    errorResponse(ErrorCode.REQUIRED_FIELDS, missingField.field());
            case RegisterServiceProviderHandler.Result.InvalidPasswordFormat ignored ->
                    errorResponse(ErrorCode.INVALID_PASSWORD_FORMAT);
            case RegisterServiceProviderHandler.Result.InvalidPhoneFormat ignored ->
                    errorResponse(ErrorCode.INVALID_PHONE_FORMAT);
            case RegisterServiceProviderHandler.Result.InvalidEmailFormat ignored ->
                    errorResponse(ErrorCode.INVALID_EMAIL_FORMAT);
            case RegisterServiceProviderHandler.Result.InvalidIdentificationFormat ignored ->
                    errorResponse(ErrorCode.INVALID_IDENTIFICATION_FORMAT);
            case RegisterServiceProviderHandler.Result.InvalidIbanFormat ignored ->
                    errorResponse(ErrorCode.INVALID_IBAN_FORMAT);
            case RegisterServiceProviderHandler.Result.CategoryNotAvailable ignored ->
                    errorResponse(ErrorCode.SERVICE_CATEGORY_UNAVAILABLE);
            case RegisterServiceProviderHandler.Result.InvalidLocation ignored ->
                    errorResponse(ErrorCode.INVALID_LOCATION);
            case RegisterServiceProviderHandler.Result.EmailAlreadyInUse ignored ->
                    errorResponse(ErrorCode.EMAIL_ALREADY_IN_USE);
            case RegisterServiceProviderHandler.Result.PhoneAlreadyInUse ignored ->
                    errorResponse(ErrorCode.PHONE_ALREADY_IN_USE);
            case RegisterServiceProviderHandler.Result.IdentificationAlreadyInUse ignored ->
                    errorResponse(ErrorCode.IDENTIFICATION_ALREADY_IN_USE);
        };
    }

    private ResponseEntity<Object> errorResponse(ErrorCode errorCode, String... params) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ErrorResponse.of(
                errorCode,
                SessionContextHolder.getSession().correlationId(),
                params));
    }
}
