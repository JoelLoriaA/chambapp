package cr.ac.ucr.chambapp.tests.handlers.commands.auth;

import cr.ac.ucr.chambapp.handlers.commands.auth.LoginHandler;
import cr.ac.ucr.chambapp.handlers.commands.auth.impl.LoginHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import cr.ac.ucr.chambapp.security.AuthenticatedUser;
import cr.ac.ucr.chambapp.security.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoginHandlerTests {

    private static final String EMAIL = "andrea.chaves@correo.cr";
    private static final String PASSWORD = "Chamba2026";
    private static final String PASSWORD_HASH = "$2a$10$hash";
    private static final String TOKEN = "jwt-token";
    private static final long LOCK_MINUTES_LEFT = 10L;

    @Mock
    private UserAccountRepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtProvider jwtProvider;
    @InjectMocks
    private LoginHandlerImpl loginHandler;

    private UserAccountEntity givenAnAccountWithFailedAttempts(int failedAttempts) {
        var account = new UserAccountEntity(EMAIL, PASSWORD_HASH, UserRole.CLIENT);
        for (int i = 0; i < failedAttempts; i++) {
            account.registerFailedAttempt();
        }
        when(repository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
        return account;
    }

    private void givenPasswordMatches(boolean matches) {
        when(passwordEncoder.matches(PASSWORD, PASSWORD_HASH)).thenReturn(matches);
    }

    private LoginHandler.Result whenLoggingIn() {
        return loginHandler.handle(new LoginHandler.Command(EMAIL, PASSWORD));
    }

    // Main flow: valid credentials issue a token and clear the failed-attempt counter.
    @Test
    public void validCredentialsReturnTokenAndResetFailedAttempts() {
        // Given
        var account = givenAnAccountWithFailedAttempts(2);
        givenPasswordMatches(true);
        when(jwtProvider.generateToken(any(AuthenticatedUser.class))).thenReturn(TOKEN);

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.Success(TOKEN), result);
        assertEquals(0, account.getFailedAttempts());
        verify(repository).save(account);
    }

    // FA-01: wrong password gives the generic error and counts the attempt.
    @Test
    public void wrongPasswordReturnsInvalidCredentialsAndCountsTheAttempt() {
        // Given
        var account = givenAnAccountWithFailedAttempts(0);
        givenPasswordMatches(false);

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.InvalidCredentials(), result);
        assertEquals(1, account.getFailedAttempts());
        verify(repository).save(account);
    }

    // FA-01: unknown email gives the same generic error and touches nothing.
    @Test
    public void unknownEmailReturnsInvalidCredentialsWithoutCheckingPassword() {
        // Given
        when(repository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.InvalidCredentials(), result);
        verifyNoInteractions(passwordEncoder, jwtProvider);
        verify(repository, never()).save(any());
    }

    // FA-02 boundary: the 5th consecutive failure locks the account, the 4th does not.
    @ParameterizedTest
    @CsvSource({
        "4, true",
        "3, false"
    })
    public void failedAttemptLocksAccountOnlyOnFifthConsecutiveFailure(int previousFailures, boolean expectLocked) {
        // Given
        var account = givenAnAccountWithFailedAttempts(previousFailures);
        givenPasswordMatches(false);

        // When
        var result = whenLoggingIn();

        // Then
        if (expectLocked) {
            assertEquals(new LoginHandler.Result.AccountLocked(UserAccountEntity.LOCK_DURATION_MINUTES), result);
            assertNotNull(account.getLockedUntil());
        } else {
            assertEquals(new LoginHandler.Result.InvalidCredentials(), result);
            assertNull(account.getLockedUntil());
        }
    }

    // FA-02: while locked, even the right password is rejected and nothing changes.
    @Test
    public void attemptWhileLockedReturnsRemainingMinutesWithoutCheckingPassword() {
        // Given
        var account = givenAnAccountWithFailedAttempts(UserAccountEntity.MAX_FAILED_ATTEMPTS);
        ReflectionTestUtils.setField(account, "lockedUntil",
                OffsetDateTime.now().plusMinutes(LOCK_MINUTES_LEFT).minusSeconds(1));

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.AccountLocked(LOCK_MINUTES_LEFT), result);
        verifyNoInteractions(passwordEncoder, jwtProvider);
        verify(repository, never()).save(any());
    }

    // FA-03: once the lock has expired a correct password logs in normally.
    @Test
    public void validCredentialsAfterLockExpiresReturnToken() {
        // Given
        var account = givenAnAccountWithFailedAttempts(UserAccountEntity.MAX_FAILED_ATTEMPTS);
        ReflectionTestUtils.setField(account, "lockedUntil", OffsetDateTime.now().minusMinutes(1));
        givenPasswordMatches(true);
        when(jwtProvider.generateToken(any(AuthenticatedUser.class))).thenReturn(TOKEN);

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.Success(TOKEN), result);
        assertEquals(0, account.getFailedAttempts());
        assertNull(account.getLockedUntil());
    }

    // FA-03 (decision A): a failure after the lock expired starts a new count at 1.
    @Test
    public void failedAttemptAfterLockExpiresStartsANewCount() {
        // Given
        var account = givenAnAccountWithFailedAttempts(UserAccountEntity.MAX_FAILED_ATTEMPTS);
        ReflectionTestUtils.setField(account, "lockedUntil", OffsetDateTime.now().minusMinutes(1));
        givenPasswordMatches(false);

        // When
        var result = whenLoggingIn();

        // Then
        assertEquals(new LoginHandler.Result.InvalidCredentials(), result);
        assertEquals(1, account.getFailedAttempts());
        assertNull(account.getLockedUntil());
    }

    // FA-01: missing or empty fields are rejected before any lookup or password check.
    @ParameterizedTest
    @CsvSource(value = {
        "NULL, Chamba2026",
        "'', Chamba2026",
        "'   ', Chamba2026",
        "andrea.chaves@correo.cr, NULL",
        "andrea.chaves@correo.cr, ''",
        "andrea.chaves@correo.cr, '   '",
        "NULL, NULL"
    }, nullValues = "NULL")
    public void missingEmailOrPasswordReturnsInvalidCredentialsWithoutTouchingDependencies(String email,
                                                                                       String password) {
        // When
        var result = loginHandler.handle(new LoginHandler.Command(email, password));

        // Then
        assertEquals(new LoginHandler.Result.InvalidCredentials(), result);
        verifyNoInteractions(repository, passwordEncoder, jwtProvider);
    }
}
