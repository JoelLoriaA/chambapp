package cr.ac.ucr.chambapp.tests.handlers.commands.verification;

import cr.ac.ucr.chambapp.handlers.commands.verification.RejectProviderProfileHandler;
import cr.ac.ucr.chambapp.handlers.commands.verification.RejectProviderProfileHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.verification.impl.RejectProviderProfileHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RejectProviderProfileHandlerTests {

    private static final UUID PROFILE_ID = UUID.randomUUID();
    private static final UUID PROVIDER_ACCOUNT_ID = UUID.randomUUID();
    private static final UUID ADMINISTRATOR_ID = UUID.randomUUID();
    private static final String IDENTIFICATION = "100000004";
    private static final String REASON = "La fotografía del documento de identidad no es legible";
    private static final String REASON_FIELD = "reason";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(15_000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(35_000);
    private static final BigDecimal COMMISSION = BigDecimal.TEN;
    private static final int MAX_REASON_LENGTH = 500;
    private static final int ABOVE_MAX_REASON_LENGTH = 501;

    @Mock
    private ProviderProfileRepository profileRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private RejectProviderProfileHandlerImpl handler;

    private ProviderProfileEntity givenAProfile(ProviderProfileStatus status) {
        var category = new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION);
        ReflectionTestUtils.setField(category, "id", UUID.randomUUID());
        var canton = new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba");
        ReflectionTestUtils.setField(canton, "id", UUID.randomUUID());
        var profile = new ProviderProfileEntity(PROVIDER_ACCOUNT_ID, IDENTIFICATION, "CR01510000000012340912",
                Set.of(category), Set.of(canton));
        ReflectionTestUtils.setField(profile, "id", PROFILE_ID);
        ReflectionTestUtils.setField(profile, "status", status);
        ReflectionTestUtils.setField(profile, "createdAt", OffsetDateTime.parse("2026-10-16T09:00:00-06:00"));
        when(profileRepository.findWithLockById(PROFILE_ID)).thenReturn(Optional.of(profile));
        return profile;
    }

    private void givenTheOwnerAccount() {
        var account = new UserAccountEntity("Daniela Rojas Brenes", "70000001", "daniela.rojas@correo.cr",
                "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", PROVIDER_ACCOUNT_ID);
        when(userAccountRepository.findById(PROVIDER_ACCOUNT_ID)).thenReturn(Optional.of(account));
    }

    @Test
    public void pendingProfileIsRejectedWithTheReason() {
        // Given
        var profile = givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION);
        when(profileRepository.save(profile)).thenReturn(profile);
        givenTheOwnerAccount();

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, REASON));

        // Then
        var rejected = assertInstanceOf(Result.Rejected.class, result);
        assertEquals("REJECTED", rejected.profile().status());
        assertEquals(REASON, rejected.profile().rejectionReason());
        assertEquals("Daniela Rojas Brenes", rejected.profile().fullName());
        assertEquals("1-0000-0004", rejected.profile().identificationNumber());
        assertNotNull(rejected.profile().decidedAt());
        assertEquals(ProviderProfileStatus.REJECTED, profile.getStatus());
        assertEquals(REASON, profile.getRejectionReason());
        assertEquals(ADMINISTRATOR_ID, profile.getDecidedBy());
        verify(profileRepository).save(profile);
    }

    @Test
    public void reasonIsTrimmedBeforeItIsSaved() {
        // Given
        var profile = givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION);
        when(profileRepository.save(profile)).thenReturn(profile);
        givenTheOwnerAccount();

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID,
                "  " + REASON + "  "));

        // Then
        assertEquals(REASON, assertInstanceOf(Result.Rejected.class, result).profile().rejectionReason());
    }

    @Test
    public void missingReasonIsRejected() {
        // When
        var result = handler.handle(
                new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, null));

        // Then
        assertEquals(new Result.MissingField(REASON_FIELD), result);
        verify(profileRepository, never()).findWithLockById(any());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void emptyReasonIsRejected() {
        // When
        var result = handler.handle(
                new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, ""));

        // Then
        assertEquals(new Result.MissingField(REASON_FIELD), result);
        verify(profileRepository, never()).findWithLockById(any());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void spacesOnlyReasonIsRejected() {
        // When
        var result = handler.handle(
                new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, "     "));

        // Then
        assertEquals(new Result.MissingField(REASON_FIELD), result);
        verify(profileRepository, never()).findWithLockById(any());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void reasonAboveFiveHundredCharactersIsRejected() {
        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID,
                "a".repeat(ABOVE_MAX_REASON_LENGTH)));

        // Then
        assertEquals(new Result.ReasonTooLong(MAX_REASON_LENGTH), result);
        verify(profileRepository, never()).findWithLockById(any());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void reasonOfExactlyFiveHundredCharactersIsAccepted() {
        // Given
        var profile = givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION);
        when(profileRepository.save(profile)).thenReturn(profile);
        givenTheOwnerAccount();
        String longestReason = "a".repeat(MAX_REASON_LENGTH);

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID,
                longestReason));

        // Then
        assertEquals(ProviderProfileStatus.REJECTED, profile.getStatus());
        assertEquals(MAX_REASON_LENGTH,
                assertInstanceOf(Result.Rejected.class, result).profile().rejectionReason().length());
    }

    @Test
    public void alreadyActiveProfileIsNotRejected() {
        // Given
        givenAProfile(ProviderProfileStatus.ACTIVE);

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, REASON));

        // Then
        assertEquals("ACTIVE", assertInstanceOf(Result.ProfileNotPending.class, result).status());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void alreadyRejectedProfileIsNotRejectedAgain() {
        // Given
        givenAProfile(ProviderProfileStatus.REJECTED);

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, REASON));

        // Then
        assertEquals("REJECTED", assertInstanceOf(Result.ProfileNotPending.class, result).status());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void unknownProfileIsNotFound() {
        // Given
        when(profileRepository.findWithLockById(PROFILE_ID)).thenReturn(Optional.empty());

        // When
        var result = handler.handle(new RejectProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID, REASON));

        // Then
        assertEquals(new Result.ProfileNotFound(), result);
        verify(profileRepository, never()).save(any());
    }
}
