package cr.ac.ucr.chambapp.tests.handlers.queries.verification;

import cr.ac.ucr.chambapp.handlers.queries.verification.GetProviderProfileReviewQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.verification.impl.GetProviderProfileReviewQueryImpl;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetProviderProfileReviewQueryTests {

    private static final UUID PROFILE_ID = UUID.randomUUID();
    private static final UUID PROVIDER_ACCOUNT_ID = UUID.randomUUID();
    private static final UUID ADMINISTRATOR_ID = UUID.randomUUID();
    private static final String IDENTIFICATION = "100000002";
    private static final String REJECTION_REASON = "La identificación no coincide con el nombre";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(15_000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(35_000);
    private static final BigDecimal COMMISSION = BigDecimal.TEN;

    @Mock
    private ProviderProfileRepository profileRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetProviderProfileReviewQueryImpl query;

    private ProviderProfileEntity givenAProfile(ProviderProfileStatus status, String reason) {
        var category = new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION);
        ReflectionTestUtils.setField(category, "id", UUID.randomUUID());
        var canton = new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba");
        ReflectionTestUtils.setField(canton, "id", UUID.randomUUID());
        var profile = new ProviderProfileEntity(PROVIDER_ACCOUNT_ID, IDENTIFICATION, "CR01510000000012340912",
                Set.of(category), Set.of(canton));
        ReflectionTestUtils.setField(profile, "id", PROFILE_ID);
        ReflectionTestUtils.setField(profile, "status", status);
        ReflectionTestUtils.setField(profile, "rejectionReason", reason);
        ReflectionTestUtils.setField(profile, "createdAt", OffsetDateTime.parse("2026-10-14T09:00:00-06:00"));
        ReflectionTestUtils.setField(profile, "updatedAt", OffsetDateTime.parse("2026-10-20T09:00:00-06:00"));
        if (status != ProviderProfileStatus.PENDING_VERIFICATION) {
            ReflectionTestUtils.setField(profile, "decidedAt", OffsetDateTime.parse("2026-10-20T09:00:00-06:00"));
            ReflectionTestUtils.setField(profile, "decidedBy", ADMINISTRATOR_ID);
        }
        when(profileRepository.findById(PROFILE_ID)).thenReturn(Optional.of(profile));
        var account = new UserAccountEntity("Mario Solís Vega", "80000004", "mario.solis@correo.cr",
                "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", PROVIDER_ACCOUNT_ID);
        when(userAccountRepository.findById(PROVIDER_ACCOUNT_ID)).thenReturn(Optional.of(account));
        return profile;
    }

    @Test
    public void pendingProfileShowsTheDeclaredDataWithoutReason() {
        // Given
        givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION, null);

        // When
        var result = query.query(PROFILE_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("Mario Solís Vega", found.profile().fullName());
        assertEquals("1-0000-0002", found.profile().identificationNumber());
        assertEquals("mario.solis@correo.cr", found.profile().email());
        assertEquals("80000004", found.profile().phone());
        assertEquals(List.of("Flete"), found.profile().categoryNames());
        assertEquals(List.of("Cartago, Turrialba"), found.profile().coverageCantons());
        assertEquals("PENDING_VERIFICATION", found.profile().status());
        assertNull(found.profile().rejectionReason());
        assertNull(found.profile().decidedAt());
    }

    @Test
    public void rejectedProfileShowsTheReasonAndTheDecisionDate() {
        // Given
        givenAProfile(ProviderProfileStatus.REJECTED, REJECTION_REASON);

        // When
        var result = query.query(PROFILE_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("REJECTED", found.profile().status());
        assertEquals(REJECTION_REASON, found.profile().rejectionReason());
        assertEquals(OffsetDateTime.parse("2026-10-20T09:00:00-06:00"), found.profile().decidedAt());
    }

    @Test
    public void unknownProfileIsNotFound() {
        // Given
        when(profileRepository.findById(PROFILE_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(PROFILE_ID);

        // Then
        assertEquals(new Result.ProfileNotFound(), result);
    }
}
