package cr.ac.ucr.chambapp.handlers.commands.auth.impl;

import cr.ac.ucr.chambapp.handlers.commands.auth.LoginHandler;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import cr.ac.ucr.chambapp.security.AuthenticatedUser;
import cr.ac.ucr.chambapp.security.JwtProvider;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class LoginHandlerImpl implements LoginHandler {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public LoginHandlerImpl(UserAccountRepository repository, PasswordEncoder passwordEncoder,
                            JwtProvider jwtProvider) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    @Override
    @Transactional
    public Result handle(Command command) {
        if (isBlank(command.email()) || isBlank(command.password())) {
            return new Result.InvalidCredentials();
        }
        Optional<UserAccountEntity> account = repository.findByEmail(command.email());
        if (account.isEmpty()) {
            return new Result.InvalidCredentials();
        }
        UserAccountEntity entity = account.get();

        if (entity.lockExpired()) {
            entity.resetCounter();
            repository.save(entity);
        }

        if (entity.isLocked()) {
            return new Result.AccountLocked(entity.minutesUntilUnlock());
        }

        if (!passwordEncoder.matches(command.password(), entity.getPasswordHash())) {
            entity.registerFailedAttempt();
            repository.save(entity);
            if (entity.getFailedAttempts() >= UserAccountEntity.MAX_FAILED_ATTEMPTS) {
                return new Result.AccountLocked(UserAccountEntity.LOCK_DURATION_MINUTES);
            }
            return new Result.InvalidCredentials();
        }

        entity.resetCounter();
        repository.save(entity);
        AuthenticatedUser user = new AuthenticatedUser(entity.getId(), entity.getEmail(), entity.getEmail(),
                entity.getPasswordHash(), List.of(new SimpleGrantedAuthority(entity.getRole().name())));
        return new Result.Success(jwtProvider.generateToken(user));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
