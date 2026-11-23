package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.RegisterClientAccountRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.RegisterClientAccountResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.accounts.RegisterClientAccountHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/auth")
public class RegisterClientAccountController {

    private final RegisterClientAccountHandler handler;

    public RegisterClientAccountController(RegisterClientAccountHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/register")
    public ResponseEntity<Object> register(@RequestBody RegisterClientAccountRequest request) {
        var result = handler.handle(new RegisterClientAccountHandler.Command(
                request.fullName(),
                request.phone(),
                request.email(),
                request.password()));

        return switch (result) {
            case RegisterClientAccountHandler.Result.Registered registered ->
                    ResponseEntity.status(HttpStatus.CREATED)
                            .<Object>body(new RegisterClientAccountResponse(
                                    registered.id(),
                                    registered.fullName(),
                                    registered.phone(),
                                    registered.email()));
            case RegisterClientAccountHandler.Result.MissingField missingField ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.REQUIRED_FIELDS, missingField.field());
            case RegisterClientAccountHandler.Result.InvalidEmailFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_EMAIL_FORMAT);
            case RegisterClientAccountHandler.Result.InvalidPhoneFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_PHONE_FORMAT);
            case RegisterClientAccountHandler.Result.InvalidPasswordFormat ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_PASSWORD_FORMAT);
            case RegisterClientAccountHandler.Result.EmailAlreadyInUse ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.EMAIL_ALREADY_IN_USE);
            case RegisterClientAccountHandler.Result.PhoneAlreadyInUse ignored ->
                    errorResponse(HttpStatus.BAD_REQUEST, ErrorCode.PHONE_ALREADY_IN_USE);
        };
    }

    private ResponseEntity<Object> errorResponse(HttpStatus status, ErrorCode errorCode, String... params) {
        return ResponseEntity.status(status).body(ErrorResponse.of(
                errorCode,
                SessionContextHolder.getSession().correlationId(),
                params));
    }
}
