package cr.ac.ucr.chambapp.tests.handlers.commands.verification;

import cr.ac.ucr.chambapp.handlers.commands.verification.ApproveProviderProfileHandler;
import cr.ac.ucr.chambapp.handlers.commands.verification.ApproveProviderProfileHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.verification.impl.ApproveProviderProfileHandlerImpl;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ApproveProviderProfileHandlerTests {

    private static final UUID PROFILE_ID = UUID.randomUUID();
    private static final UUID PROVIDER_ACCOUNT_ID = UUID.randomUUID();
    private static final UUID ADMINISTRATOR_ID = UUID.randomUUID();
    private static final String IDENTIFICATION = "100000002";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(15_000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(35_000);
    private static final BigDecimal COMMISSION = BigDecimal.TEN;

    @Mock
    private ProviderProfileRepository profileRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private ApproveProviderProfileHandlerImpl handler;

    private ProviderProfileEntity givenAProfile(ProviderProfileStatus status) {
        var category = new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION);
        ReflectionTestUtils.setField(category, "id", UUID.randomUUID());
        var canton = new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba");
        ReflectionTestUtils.setField(canton, "id", UUID.randomUUID());
        var profile = new ProviderProfileEntity(PROVIDER_ACCOUNT_ID, IDENTIFICATION, "CR01510000000012340912",
                Set.of(category), Set.of(canton));
        ReflectionTestUtils.setField(profile, "id", PROFILE_ID);
        ReflectionTestUtils.setField(profile, "status", status);
        ReflectionTestUtils.setField(profile, "createdAt", OffsetDateTime.parse("2026-10-14T09:00:00-06:00"));
        when(profileRepository.findWithLockById(PROFILE_ID)).thenReturn(Optional.of(profile));
        return profile;
    }

    private void givenTheOwnerAccount() {
        var account = new UserAccountEntity("Mario Solís Vega", "80000004", "mario.solis@correo.cr",
                "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", PROVIDER_ACCOUNT_ID);
        when(userAccountRepository.findById(PROVIDER_ACCOUNT_ID)).thenReturn(Optional.of(account));
    }

    @Test
    public void pendingProfileIsApprovedAndBecomesActive() {
        // Given
        var profile = givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION);
        when(profileRepository.save(profile)).thenReturn(profile);
        givenTheOwnerAccount();

        // When
        var result = handler.handle(new ApproveProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID));

        // Then
        var approved = assertInstanceOf(Result.Approved.class, result);
        assertEquals(PROFILE_ID, approved.profile().id());
        assertEquals("ACTIVE", approved.profile().status());
        assertEquals("Mario Solís Vega", approved.profile().fullName());
        assertEquals("1-0000-0002", approved.profile().identificationNumber());
        assertEquals(List.of("Flete"), approved.profile().categoryNames());
        assertEquals(List.of("Cartago, Turrialba"), approved.profile().coverageCantons());
        assertNull(approved.profile().rejectionReason());
        assertNotNull(approved.profile().decidedAt());
        assertEquals(ProviderProfileStatus.ACTIVE, profile.getStatus());
        assertEquals(ADMINISTRATOR_ID, profile.getDecidedBy());
        verify(profileRepository).save(profile);
    }

    @Test
    public void alreadyActiveProfileIsNotApprovedAgain() {
        // Given
        givenAProfile(ProviderProfileStatus.ACTIVE);

        // When
        var result = handler.handle(new ApproveProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID));

        // Then
        var notPending = assertInstanceOf(Result.ProfileNotPending.class, result);
        assertEquals("ACTIVE", notPending.status());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void alreadyRejectedProfileIsNotApproved() {
        // Given
        givenAProfile(ProviderProfileStatus.REJECTED);

        // When
        var result = handler.handle(new ApproveProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID));

        // Then
        assertEquals("REJECTED", assertInstanceOf(Result.ProfileNotPending.class, result).status());
        verify(profileRepository, never()).save(any());
    }

    @Test
    public void unknownProfileIsNotFound() {
        // Given
        when(profileRepository.findWithLockById(PROFILE_ID)).thenReturn(Optional.empty());

        // When
        var result = handler.handle(new ApproveProviderProfileHandler.Command(PROFILE_ID, ADMINISTRATOR_ID));

        // Then
        assertEquals(new Result.ProfileNotFound(), result);
        verify(profileRepository, never()).save(any());
    }
}
