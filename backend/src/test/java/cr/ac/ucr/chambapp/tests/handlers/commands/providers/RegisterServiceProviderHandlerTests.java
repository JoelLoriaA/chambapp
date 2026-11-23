package cr.ac.ucr.chambapp.tests.handlers.commands.providers;

import cr.ac.ucr.chambapp.handlers.commands.providers.RegisterServiceProviderHandler.Command;
import cr.ac.ucr.chambapp.handlers.commands.providers.RegisterServiceProviderHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.providers.impl.RegisterServiceProviderHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RegisterServiceProviderHandlerTests {

    private static final String FULL_NAME = "Mario Solís Vega";
    private static final String IDENTIFICATION = "1-0000-0003";
    private static final String IDENTIFICATION_STORED = "100000003";
    private static final String PHONE = "8000-0004";
    private static final String PHONE_STORED = "80000004";
    private static final String EMAIL = "mario.solis@correo.cr";
    private static final String PASSWORD = "Fletes2026";
    private static final String PASSWORD_HASH = "$2a$12$hashed-password";
    private static final String IBAN = "CR01510000000012344471";
    private static final String IBAN_LAST4 = "4471";
    private static final int LONG_EMAIL_LENGTH = 250;

    private static final UUID CATEGORY_ID = UUID.randomUUID();
    private static final UUID OTHER_CATEGORY_ID = UUID.randomUUID();
    private static final UUID CANTON_ID = UUID.randomUUID();
    private static final UUID OTHER_CANTON_ID = UUID.randomUUID();
    private static final UUID ACCOUNT_ID = UUID.randomUUID();

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private ProviderProfileRepository profileRepository;
    @Mock
    private ServiceCategoryRepository categoryRepository;
    @Mock
    private CantonRepository cantonRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private RegisterServiceProviderHandlerImpl handler;

    // ---------- helpers ----------

    private static ServiceCategoryEntity category(String name) {
        return new ServiceCategoryEntity(name, BigDecimal.valueOf(1), BigDecimal.valueOf(2), BigDecimal.ONE);
    }

    private static CantonEntity canton(String name) {
        return new CantonEntity(new ProvinceEntity("Cartago"), name);
    }

    private static Command validCommand() {
        return new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID));
    }

    /** Every datum is valid and available: the happy path. */
    private void givenEverythingIsAvailable() {
        lenient().when(categoryRepository.findAllById(any()))
                .thenReturn(List.of(category("Flete")));
        lenient().when(cantonRepository.findAllById(any()))
                .thenReturn(List.of(canton("Cartago")));
        lenient().when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);
        lenient().when(userAccountRepository.save(any(UserAccountEntity.class))).thenAnswer(invocation -> {
            UserAccountEntity account = invocation.getArgument(0);
            ReflectionTestUtils.setField(account, "id", ACCOUNT_ID);
            return account;
        });
        lenient().when(profileRepository.save(any(ProviderProfileEntity.class))).then(returnsFirstArg());
    }

    private void thenNothingWasSaved() {
        verify(userAccountRepository, never()).save(any());
        verify(profileRepository, never()).save(any());
    }

    private UserAccountEntity savedAccount() {
        var captor = ArgumentCaptor.forClass(UserAccountEntity.class);
        verify(userAccountRepository).save(captor.capture());
        return captor.getValue();
    }

    private ProviderProfileEntity savedProfile() {
        var captor = ArgumentCaptor.forClass(ProviderProfileEntity.class);
        verify(profileRepository).save(captor.capture());
        return captor.getValue();
    }

    // ---------- US1: valid registration ----------

    @Test
    public void validRegistrationSavesAServiceProviderAccountAndAPendingProfile() {
        // Given
        givenEverythingIsAvailable();

        // When
        var result = handler.handle(validCommand());

        // Then
        var registered = assertInstanceOf(Result.Registered.class, result);
        assertEquals(ACCOUNT_ID, registered.accountId());
        assertEquals(FULL_NAME, registered.fullName());
        assertEquals("PENDING_VERIFICATION", registered.status());
        assertEquals(ProviderProfileStatus.PENDING_VERIFICATION, savedProfile().getStatus());
    }

    @Test
    public void passwordIsStoredHashed() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(validCommand());

        // Then
        assertEquals(PASSWORD_HASH, savedAccount().getPasswordHash());
        assertNotEquals(PASSWORD, savedAccount().getPasswordHash());
    }

    @Test
    public void cedulaWithHyphensIsStoredWithoutThem() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(validCommand());

        // Then
        assertEquals(IDENTIFICATION_STORED, savedProfile().getIdentificationNumber());
    }

    @Test
    public void phoneIsStoredWithoutHyphens() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(validCommand());

        // Then
        assertEquals(PHONE_STORED, savedAccount().getPhone());
    }

    @Test
    public void emailIsStoredLowerCaseAndTrimmed() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, "  Mario.Solis@Correo.CR ", PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertEquals(EMAIL, savedAccount().getEmail());
    }

    @Test
    public void ibanIsStoredCompleteUpperCaseWithoutSpaces() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD,
                " cr01 5100 0000 0012 3444 71 ", List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertEquals(IBAN, savedProfile().getBankAccountIban());
    }

    @Test
    public void resultShowsOnlyTheLastFourDigitsOfTheIban() {
        // Given
        givenEverythingIsAvailable();

        // When
        var result = handler.handle(validCommand());

        // Then
        var registered = assertInstanceOf(Result.Registered.class, result);
        assertEquals(IBAN_LAST4, registered.bankAccountLast4());
    }

    @Test
    public void profileKeepsAllCategoriesAndCantons() {
        // Given
        givenEverythingIsAvailable();
        when(categoryRepository.findAllById(any()))
                .thenReturn(List.of(category("Flete"), category("Plomería")));
        when(cantonRepository.findAllById(any()))
                .thenReturn(List.of(canton("Cartago"), canton("Paraíso")));

        // When
        handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID, OTHER_CATEGORY_ID), List.of(CANTON_ID, OTHER_CANTON_ID)));

        // Then
        var profile = savedProfile();
        assertEquals(2, profile.getCategories().size());
        assertEquals(2, profile.getCoverageCantons().size());
    }

    @Test
    public void duplicatedCategoryAndCantonIdsCountOnce() {
        // Given
        givenEverythingIsAvailable();

        // When
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID, CATEGORY_ID), List.of(CANTON_ID, CANTON_ID)));

        // Then
        assertInstanceOf(Result.Registered.class, result);
        verify(categoryRepository).findAllById(Set.of(CATEGORY_ID));
        verify(cantonRepository).findAllById(Set.of(CANTON_ID));
    }

    @Test
    public void accountHasTheServiceProviderRole() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(validCommand());

        // Then
        assertEquals(UserRole.SERVICE_PROVIDER, savedAccount().getRole());
    }

    @Test
    public void profileIsCreatedAfterTheAccountWithItsId() {
        // Given
        givenEverythingIsAvailable();

        // When
        handler.handle(validCommand());

        // Then
        InOrder order = inOrder(userAccountRepository, profileRepository);
        order.verify(userAccountRepository).save(any(UserAccountEntity.class));
        order.verify(profileRepository).save(any(ProviderProfileEntity.class));
        assertEquals(ACCOUNT_ID, savedProfile().getAccountId());
    }

    // ---------- US2: missing data ----------

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void missingFullNameIsReported(String value) {
        var result = handler.handle(new Command(value, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("fullName"), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void missingIdentificationIsReported(String value) {
        var result = handler.handle(new Command(FULL_NAME, value, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("identificationNumber"), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void missingPhoneIsReported(String value) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, value, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("phone"), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void missingEmailIsReported(String value) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, value, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("email"), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @NullAndEmptySource
    public void missingPasswordIsReported(String value) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, value, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("password"), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void missingBankAccountIsReported(String value) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, value,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("bankAccountIban"), result);
        thenNothingWasSaved();
    }

    @Test
    public void emptyOrNullCategoriesAreReported() {
        var empty = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(), List.of(CANTON_ID)));
        var missing = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                null, List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("categoryIds"), empty);
        assertEquals(new Result.MissingField("categoryIds"), missing);
        thenNothingWasSaved();
    }

    @Test
    public void emptyOrNullCantonsAreReported() {
        var empty = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of()));
        var missing = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), null));

        assertEquals(new Result.MissingField("cantonIds"), empty);
        assertEquals(new Result.MissingField("cantonIds"), missing);
        thenNothingWasSaved();
    }

    @Test
    public void bankAccountMissingIsReportedWhenEverythingElseIsComplete() {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, null,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.MissingField("bankAccountIban"), result);
        thenNothingWasSaved();
    }

    @Test
    public void missingFieldsAreReportedInTheOrderOfTheUseCase() {
        var allMissing = handler.handle(new Command(null, null, null, null, null, null, null, null));
        var fromIdentification = handler.handle(new Command(FULL_NAME, null, null, null, null, null, null, null));
        var fromPhone = handler.handle(new Command(FULL_NAME, IDENTIFICATION, null, null, null, null, null, null));
        var fromEmail = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, null, null, null, null, null));
        var fromPassword = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, null, null,
                null, null));
        var fromBankAccount = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, null,
                null, null));
        var fromCategories = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                null, null));
        var fromCantons = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), null));

        assertEquals(new Result.MissingField("fullName"), allMissing);
        assertEquals(new Result.MissingField("identificationNumber"), fromIdentification);
        assertEquals(new Result.MissingField("phone"), fromPhone);
        assertEquals(new Result.MissingField("email"), fromEmail);
        assertEquals(new Result.MissingField("password"), fromPassword);
        assertEquals(new Result.MissingField("bankAccountIban"), fromBankAccount);
        assertEquals(new Result.MissingField("categoryIds"), fromCategories);
        assertEquals(new Result.MissingField("cantonIds"), fromCantons);
        thenNothingWasSaved();
    }

    // ---------- US2: formats ----------

    @ParameterizedTest
    @ValueSource(strings = {"Fletes1", "Fletesfletes", "12345678"})
    public void invalidPasswordIsRejected(String password) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, password, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidPasswordFormat(), result);
        thenNothingWasSaved();
    }

    @Test
    public void passwordWithSpacesAtTheEndsIsNotTrimmed() {
        // Given: "Flete26 " has 8 characters only because of the trailing space, so it is valid only untrimmed
        givenEverythingIsAvailable();
        lenient().when(passwordEncoder.encode("Flete26 ")).thenReturn(PASSWORD_HASH);

        // When
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, "Flete26 ", IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertInstanceOf(Result.Registered.class, result);
        verify(passwordEncoder).encode("Flete26 ");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567", "123456789", "8830-112a", "abcdefgh"})
    public void invalidPhoneIsRejected(String phone) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, phone, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidPhoneFormat(), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @ValueSource(strings = {"mario.solis.correo.cr", "mario solis@correo.cr", "mario@", "@correo.cr"})
    public void invalidEmailIsRejected(String email) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, email, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidEmailFormat(), result);
        thenNothingWasSaved();
    }

    @Test
    public void emailLongerThan254CharactersIsRejected() {
        var longEmail = "a".repeat(LONG_EMAIL_LENGTH) + "@correo.cr";

        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, longEmail, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidEmailFormat(), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1-0000-000", "1-0000-00031", "1-0000-000a", "abcdefghi"})
    public void invalidCedulaIsRejected(String identification) {
        var result = handler.handle(new Command(FULL_NAME, identification, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidIdentificationFormat(), result);
        thenNothingWasSaved();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ES0151000000001234447",
            "CR0151000000001234447",
            "CR015100000000123444712",
            "CR0151000000001234447A",
            "CRABCDEFGHIJKLMNOPQRST"})
    public void invalidIbanIsRejected(String iban) {
        var result = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, iban,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        assertEquals(new Result.InvalidIbanFormat(), result);
        thenNothingWasSaved();
    }

    // ---------- US2: categories and cantons ----------

    @Test
    public void inactiveCategoryIsNotAvailable() {
        // Given
        var inactive = category("Flete");
        inactive.deactivate();
        when(categoryRepository.findAllById(any())).thenReturn(List.of(inactive));

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.CategoryNotAvailable(), result);
        thenNothingWasSaved();
    }

    @Test
    public void unknownCategoryIsNotAvailable() {
        // Given
        when(categoryRepository.findAllById(any())).thenReturn(List.of());

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.CategoryNotAvailable(), result);
        thenNothingWasSaved();
    }

    @Test
    public void unknownCantonIsAnInvalidLocation() {
        // Given
        when(categoryRepository.findAllById(any())).thenReturn(List.of(category("Flete")));
        when(cantonRepository.findAllById(any())).thenReturn(List.of());

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.InvalidLocation(), result);
        thenNothingWasSaved();
    }

    @Test
    public void checkOrderIsFormatsBeforeCategoriesBeforeUniqueness() {
        // Given: invalid IBAN while the category is also unknown and the e-mail is taken
        lenient().when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When
        var badFormat = handler.handle(new Command(FULL_NAME, IDENTIFICATION, PHONE, EMAIL, PASSWORD, "CR1",
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertEquals(new Result.InvalidIbanFormat(), badFormat);
        verifyNoInteractions(categoryRepository, cantonRepository);
        verify(userAccountRepository, never()).existsByEmail(any());

        // Given: categories fail before the uniqueness lookups
        when(categoryRepository.findAllById(any())).thenReturn(List.of());

        // When
        var badCategory = handler.handle(validCommand());

        // Then
        assertEquals(new Result.CategoryNotAvailable(), badCategory);
        verify(userAccountRepository, never()).existsByEmail(any());
    }

    // ---------- US3: duplicates ----------

    private void givenCatalogsAreFine() {
        when(categoryRepository.findAllById(any())).thenReturn(List.of(category("Flete")));
        when(cantonRepository.findAllById(any())).thenReturn(List.of(canton("Cartago")));
    }

    @Test
    public void emailAlreadyInUseIsRejected() {
        // Given: the e-mail may belong to a client account, the check does not look at the role
        givenCatalogsAreFine();
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.EmailAlreadyInUse(), result);
        thenNothingWasSaved();
    }

    @Test
    public void phoneAlreadyInUseIsRejected() {
        // Given
        givenCatalogsAreFine();
        when(userAccountRepository.existsByPhone(PHONE_STORED)).thenReturn(true);

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.PhoneAlreadyInUse(), result);
        thenNothingWasSaved();
    }

    @Test
    public void identificationAlreadyInUseIsRejected() {
        // Given
        givenCatalogsAreFine();
        when(profileRepository.existsByIdentificationNumber(IDENTIFICATION_STORED)).thenReturn(true);

        // When
        var result = handler.handle(validCommand());

        // Then
        assertEquals(new Result.IdentificationAlreadyInUse(), result);
        thenNothingWasSaved();
    }

    @Test
    public void identificationWithHyphensMatchesTheStoredOneWithout() {
        // Given
        givenCatalogsAreFine();
        when(profileRepository.existsByIdentificationNumber("100000001")).thenReturn(true);

        // When
        var result = handler.handle(new Command(FULL_NAME, "1-0000-0001", PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertEquals(new Result.IdentificationAlreadyInUse(), result);
        verify(profileRepository).existsByIdentificationNumber("100000001");
    }

    @Test
    public void duplicateRejectionNeverSavesAnything() {
        // Given
        givenCatalogsAreFine();
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When
        handler.handle(validCommand());

        // Then
        thenNothingWasSaved();
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    public void emailCheckComesBeforePhoneAndPhoneBeforeIdentification() {
        // Given: everything is duplicated
        givenCatalogsAreFine();
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When
        var first = handler.handle(validCommand());

        // Then
        assertEquals(new Result.EmailAlreadyInUse(), first);
        verify(userAccountRepository, never()).existsByPhone(any());
        verify(profileRepository, never()).existsByIdentificationNumber(any());

        // Given: the e-mail is free but the phone and the cédula are taken
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userAccountRepository.existsByPhone(PHONE_STORED)).thenReturn(true);

        // When
        var second = handler.handle(validCommand());

        // Then
        assertEquals(new Result.PhoneAlreadyInUse(), second);
        verify(profileRepository, never()).existsByIdentificationNumber(any());
    }

    // ---------- US1: atomicity ----------

    @Test
    public void accountIsNotSavedWhenAnyCheckFails() {
        // Given
        givenCatalogsAreFine();
        when(userAccountRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When
        var duplicated = handler.handle(validCommand());
        var missing = handler.handle(new Command(null, IDENTIFICATION, PHONE, EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));
        var badPhone = handler.handle(new Command(FULL_NAME, IDENTIFICATION, "1", EMAIL, PASSWORD, IBAN,
                List.of(CATEGORY_ID), List.of(CANTON_ID)));

        // Then
        assertInstanceOf(Result.EmailAlreadyInUse.class, duplicated);
        assertInstanceOf(Result.MissingField.class, missing);
        assertInstanceOf(Result.InvalidPhoneFormat.class, badPhone);
        thenNothingWasSaved();
    }

    @Test
    public void handleIsTransactional() throws NoSuchMethodException {
        // A unit test cannot exercise the rollback (checked end to end), but it can pin the annotation
        Method method = RegisterServiceProviderHandlerImpl.class.getMethod("handle", Command.class);

        assertTrue(method.isAnnotationPresent(Transactional.class));
    }
}
