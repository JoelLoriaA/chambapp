package cr.ac.ucr.chambapp.tests.handlers.commands.accounts;

import cr.ac.ucr.chambapp.handlers.commands.accounts.RegisterClientAccountHandler;
import cr.ac.ucr.chambapp.handlers.commands.accounts.impl.RegisterClientAccountHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RegisterClientAccountHandlerTests {

    private static final String FULL_NAME = "Andrea Chaves Rojas";
    private static final String PHONE = "8000-0002";
    private static final String EMAIL = "andrea.chaves@correo.cr";
    private static final String PASSWORD = "Chamba12";
    private static final String PASSWORD_HASH = "$2a$12$hashed-password";

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegisterClientAccountHandlerImpl handler;

    @Test
    public void validRegistrationSavesClientAccountWithHashedPassword() {
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);
        when(userAccountRepository.save(any(UserAccountEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        handler.handle(validCommand());

        ArgumentCaptor<UserAccountEntity> accountCaptor = ArgumentCaptor.forClass(UserAccountEntity.class);
        verify(userAccountRepository).save(accountCaptor.capture());
        UserAccountEntity savedAccount = accountCaptor.getValue();
        assertEquals(UserRole.CLIENT, savedAccount.getRole());
        assertEquals(PASSWORD_HASH, savedAccount.getPasswordHash());
        assertNotEquals(PASSWORD, savedAccount.getPasswordHash());
    }

    @Test
    public void validRegistrationReturnsTheCreatedAccount() {
        UUID accountId = UUID.randomUUID();
        UserAccountEntity savedAccount = mock(UserAccountEntity.class);
        when(savedAccount.getId()).thenReturn(accountId);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);
        when(userAccountRepository.save(any(UserAccountEntity.class))).thenReturn(savedAccount);

        RegisterClientAccountHandler.Result result = handler.handle(validCommand());

        assertEquals(
                new RegisterClientAccountHandler.Result.Registered(
                        accountId,
                        FULL_NAME,
                        "80000002",
                        EMAIL),
                result);
    }

    @Test
    public void emailIsStoredTrimmedAndLowerCased() {
        String enteredEmail = "  Andrea.Chaves@Correo.cr  ";
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);
        when(userAccountRepository.save(any(UserAccountEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        handler.handle(new RegisterClientAccountHandler.Command(
                FULL_NAME,
                PHONE,
                enteredEmail,
                PASSWORD));

        ArgumentCaptor<UserAccountEntity> accountCaptor = ArgumentCaptor.forClass(UserAccountEntity.class);
        verify(userAccountRepository).save(accountCaptor.capture());
        assertEquals("andrea.chaves@correo.cr", accountCaptor.getValue().getEmail());
    }

    @ParameterizedTest
    @CsvSource(
            value = {
                    "fullName,null",
                    "fullName,''",
                    "fullName,'   '",
                    "phone,null",
                    "phone,''",
                    "phone,'   '",
                    "email,null",
                    "email,''",
                    "email,'   '",
                    "password,null",
                    "password,''"
            },
            nullValues = "null")
    public void missingFieldsAreRejected(String field, String value) {
        RegisterClientAccountHandler.Command command = commandWithFieldValue(field, value);

        RegisterClientAccountHandler.Result result = handler.handle(command);

        assertEquals(new RegisterClientAccountHandler.Result.MissingField(field), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"chamba", "12345678", "Chamba1"})
    public void invalidPasswordsAreRejected(String password) {
        RegisterClientAccountHandler.Result result = handler.handle(new RegisterClientAccountHandler.Command(
                FULL_NAME,
                PHONE,
                EMAIL,
                password));

        assertEquals(new RegisterClientAccountHandler.Result.InvalidPasswordFormat(), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "123456789", "abcdefgh"})
    public void invalidPhonesAreRejected(String phone) {
        RegisterClientAccountHandler.Result result = handler.handle(new RegisterClientAccountHandler.Command(
                FULL_NAME,
                phone,
                EMAIL,
                PASSWORD));

        assertEquals(new RegisterClientAccountHandler.Result.InvalidPhoneFormat(), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"andrea.correo.cr", "andrea@"})
    public void invalidEmailsAreRejected(String email) {
        RegisterClientAccountHandler.Result result = handler.handle(new RegisterClientAccountHandler.Command(
                FULL_NAME,
                PHONE,
                email,
                PASSWORD));

        assertEquals(new RegisterClientAccountHandler.Result.InvalidEmailFormat(), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    @Test
    public void emailAlreadyInUseIsRejected() {
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        RegisterClientAccountHandler.Result result = handler.handle(validCommand());

        assertEquals(new RegisterClientAccountHandler.Result.EmailAlreadyInUse(), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    @Test
    public void phoneAlreadyInUseIsRejected() {
        when(userAccountRepository.existsByPhone("80000002")).thenReturn(true);

        RegisterClientAccountHandler.Result result = handler.handle(validCommand());

        assertEquals(new RegisterClientAccountHandler.Result.PhoneAlreadyInUse(), result);
        verify(userAccountRepository, never()).save(any(UserAccountEntity.class));
    }

    private RegisterClientAccountHandler.Command validCommand() {
        return new RegisterClientAccountHandler.Command(FULL_NAME, PHONE, EMAIL, PASSWORD);
    }

    private RegisterClientAccountHandler.Command commandWithFieldValue(String field, String value) {
        return switch (field) {
            case "fullName" -> new RegisterClientAccountHandler.Command(value, PHONE, EMAIL, PASSWORD);
            case "phone" -> new RegisterClientAccountHandler.Command(FULL_NAME, value, EMAIL, PASSWORD);
            case "email" -> new RegisterClientAccountHandler.Command(FULL_NAME, PHONE, value, PASSWORD);
            case "password" -> new RegisterClientAccountHandler.Command(FULL_NAME, PHONE, EMAIL, value);
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
    }
}
