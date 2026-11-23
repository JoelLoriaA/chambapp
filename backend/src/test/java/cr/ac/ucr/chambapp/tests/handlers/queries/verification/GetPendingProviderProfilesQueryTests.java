package cr.ac.ucr.chambapp.tests.handlers.queries.verification;

import cr.ac.ucr.chambapp.handlers.queries.verification.GetPendingProviderProfilesQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.verification.impl.GetPendingProviderProfilesQueryImpl;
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
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetPendingProviderProfilesQueryTests {

    private static final String MARIO_IDENTIFICATION = "100000002";
    private static final String DANIELA_IDENTIFICATION = "100000004";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(15_000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(35_000);
    private static final BigDecimal COMMISSION = BigDecimal.TEN;

    @Mock
    private ProviderProfileRepository profileRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetPendingProviderProfilesQueryImpl query;

    private static ServiceCategoryEntity category(String name) {
        var category = new ServiceCategoryEntity(name, MIN_FEE, MAX_FEE, COMMISSION);
        ReflectionTestUtils.setField(category, "id", UUID.randomUUID());
        return category;
    }

    private static CantonEntity canton(String provinceName, String cantonName) {
        var canton = new CantonEntity(new ProvinceEntity(provinceName), cantonName);
        ReflectionTestUtils.setField(canton, "id", UUID.randomUUID());
        return canton;
    }

    private static UserAccountEntity pendingProvider(String fullName, String email, String phone,
                                                     UUID accountId) {
        var account = new UserAccountEntity(fullName, phone, email, "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", accountId);
        return account;
    }

    private ProviderProfileEntity givenAProfile(UUID accountId, String identification,
                                                Set<ServiceCategoryEntity> categories,
                                                Set<CantonEntity> cantons,
                                                OffsetDateTime registeredAt) {
        var profile = new ProviderProfileEntity(accountId, identification, "CR01510000000012340912",
                categories, cantons);
        ReflectionTestUtils.setField(profile, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(profile, "status", ProviderProfileStatus.PENDING_VERIFICATION);
        ReflectionTestUtils.setField(profile, "createdAt", registeredAt);
        return profile;
    }

    @Test
    public void oldestProfileIsListedFirstWithItsDeclaredData() {
        // Given
        UUID marioAccount = UUID.randomUUID();
        UUID danielaAccount = UUID.randomUUID();
        var flete = category("Flete");
        var septic = category("Limpieza de tanque séptico");
        var cartago = canton("Cartago", "Cartago");
        var paraise = canton("Cartago", "Paraíso");
        var mario = givenAProfile(marioAccount, MARIO_IDENTIFICATION, Set.of(flete),
                Set.of(paraise, cartago), OffsetDateTime.parse("2026-10-14T09:00:00-06:00"));
        var daniela = givenAProfile(danielaAccount, DANIELA_IDENTIFICATION, Set.of(septic),
                Set.of(cartago), OffsetDateTime.parse("2026-10-16T09:00:00-06:00"));
        when(profileRepository.findPendingForVerification()).thenReturn(List.of(mario, daniela));
        when(userAccountRepository.findAllById(List.of(marioAccount, danielaAccount))).thenReturn(List.of(
                pendingProvider("Mario Solís Vega", "mario.solis@correo.cr", "80000004", marioAccount),
                pendingProvider("Daniela Rojas Brenes", "daniela.rojas@correo.cr", "70000001", danielaAccount)));

        // When
        var result = query.query();

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals(2, found.profiles().size());
        var first = found.profiles().get(0);
        assertEquals("Mario Solís Vega", first.fullName());
        assertEquals("1-0000-0002", first.identificationNumber());
        assertEquals("mario.solis@correo.cr", first.email());
        assertEquals("80000004", first.phone());
        assertEquals(List.of("Flete"), first.categoryNames());
        assertEquals(List.of("Cartago, Cartago", "Cartago, Paraíso"), first.coverageCantons());
        assertEquals("Daniela Rojas Brenes", found.profiles().get(1).fullName());
    }

    @Test
    public void noPendingProfilesReturnsAnEmptyList() {
        // Given
        when(profileRepository.findPendingForVerification()).thenReturn(List.of());

        // When
        var result = query.query();

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertTrue(found.profiles().isEmpty());
    }

    @Test
    public void profileWithoutItsAccountIsSkipped() {
        // Given
        UUID account = UUID.randomUUID();
        var profile = givenAProfile(account, MARIO_IDENTIFICATION, Set.of(category("Flete")),
                Set.of(canton("Cartago", "Cartago")), OffsetDateTime.parse("2026-10-14T09:00:00-06:00"));
        when(profileRepository.findPendingForVerification()).thenReturn(List.of(profile));
        when(userAccountRepository.findAllById(List.of(account))).thenReturn(List.of());

        // When
        var result = query.query();

        // Then
        assertTrue(assertInstanceOf(Result.Found.class, result).profiles().isEmpty());
    }
}
