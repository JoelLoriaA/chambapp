package cr.ac.ucr.chambapp.tests.handlers.queries.providers;

import cr.ac.ucr.chambapp.handlers.queries.providers.GetProviderProfileQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.providers.impl.GetProviderProfileQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileEntity;
import cr.ac.ucr.chambapp.persistence.model.ProviderProfileStatus;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetProviderProfileQueryTests {

    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final String IDENTIFICATION = "100000001";
    private static final String IBAN = "CR01510000000012340912";
    private static final String REJECTION_REASON = "La cédula no coincide con el nombre";

    @Mock
    private ProviderProfileRepository profileRepository;
    @InjectMocks
    private GetProviderProfileQueryImpl query;

    private ProviderProfileEntity givenAProfile(ProviderProfileStatus status, String reason) {
        var profile = new ProviderProfileEntity(PROVIDER_ID, IDENTIFICATION, IBAN, Set.of(), Set.of());
        ReflectionTestUtils.setField(profile, "status", status);
        ReflectionTestUtils.setField(profile, "rejectionReason", reason);
        when(profileRepository.findByAccountId(PROVIDER_ID)).thenReturn(Optional.of(profile));
        return profile;
    }

    @Test
    public void pendingProfileReturnsStatusAndNoReason() {
        // Given
        givenAProfile(ProviderProfileStatus.PENDING_VERIFICATION, null);

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("PENDING_VERIFICATION", found.status());
        assertNull(found.rejectionReason());
    }

    @Test
    public void rejectedProfileReturnsStatusAndReason() {
        // Given
        givenAProfile(ProviderProfileStatus.REJECTED, REJECTION_REASON);

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("REJECTED", found.status());
        assertEquals(REJECTION_REASON, found.rejectionReason());
    }

    @Test
    public void rejectedProfileWithoutReasonReturnsNullReason() {
        // Given
        givenAProfile(ProviderProfileStatus.REJECTED, null);

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("REJECTED", found.status());
        assertNull(found.rejectionReason());
    }

    @Test
    public void activeProfileReturnsActive() {
        // Given
        givenAProfile(ProviderProfileStatus.ACTIVE, null);

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        assertEquals("ACTIVE", assertInstanceOf(Result.Found.class, result).status());
    }

    @Test
    public void returnsOnlyTheLastFourDigitsOfTheIban() {
        // Given
        givenAProfile(ProviderProfileStatus.ACTIVE, null);

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("0912", found.bankAccountLast4());
    }

    @Test
    public void providerWithoutProfileIsNotFound() {
        // Given
        when(profileRepository.findByAccountId(PROVIDER_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        assertEquals(new Result.NotFound(), result);
    }
}
