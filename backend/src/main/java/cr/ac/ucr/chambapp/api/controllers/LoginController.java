package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.LoginRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.LoginResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.auth.LoginHandler;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/public/auth/login")
public class LoginController {

    private final LoginHandler loginHandler;

    public LoginController(LoginHandler loginHandler) {
        this.loginHandler = loginHandler;
    }

    @PostMapping
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        UUID correlationId = SessionContextHolder.getSession().correlationId();
        return switch (loginHandler.handle(new LoginHandler.Command(request.email(), request.password()))) {
            case LoginHandler.Result.Success success -> ResponseEntity.ok(new LoginResponse(success.token()));
            case LoginHandler.Result.InvalidCredentials ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.INVALID_CREDENTIALS, correlationId));
            case LoginHandler.Result.AccountLocked locked -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.ACCOUNT_LOCKED, correlationId,
                            String.valueOf(locked.minutesRemaining())));
        };
    }
}
