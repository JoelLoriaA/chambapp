package cr.ac.ucr.chambapp.tests.handlers.queries.services;

import cr.ac.ucr.chambapp.handlers.queries.services.GetServiceTrackingQuery;
import cr.ac.ucr.chambapp.handlers.queries.services.GetServiceTrackingQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.services.impl.GetServiceTrackingQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatus;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetServiceTrackingQueryTests {

    private static final UUID SERVICE_ID = UUID.randomUUID();
    private static final UUID ANDREA_ID = UUID.randomUUID();
    private static final UUID JORGE_ID = UUID.randomUUID();
    private static final UUID STRANGER_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal FEE = BigDecimal.valueOf(30000);
    private static final String ADDRESS = "Frente a la iglesia de Paraíso";
    private static final String ANDREA_EMAIL = "andrea.chaves@correo.cr";
    private static final String JORGE_EMAIL = "jorge.brenes@correo.cr";

    @Mock
    private ServiceRepository serviceRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetServiceTrackingQueryImpl query;

    private ServiceEntity givenAServiceIn(ServiceStatus status) {
        var request = new ServiceRequestEntity("SOL-0217", ANDREA_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"), ADDRESS, "Fuga de agua");
        var service = new ServiceEntity(request, ANDREA_ID, JORGE_ID, FEE);
        ReflectionTestUtils.setField(service, "id", SERVICE_ID);
        service.advanceTo(status);
        when(serviceRepository.findById(SERVICE_ID)).thenReturn(Optional.of(service));
        return service;
    }

    private void givenBothAccountsExist() {
        when(userAccountRepository.findAllById(List.of(ANDREA_ID, JORGE_ID))).thenReturn(List.of(
                account(ANDREA_ID, ANDREA_EMAIL, UserRole.CLIENT),
                account(JORGE_ID, JORGE_EMAIL, UserRole.SERVICE_PROVIDER)));
    }

    private UserAccountEntity account(UUID id, String email, UserRole role) {
        var account = new UserAccountEntity(email, "hash", role);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    private GetServiceTrackingQuery.ServiceTrackingDetails whenQueriedBy(UUID accountId) {
        var result = query.query(new GetServiceTrackingQuery.Query(accountId, SERVICE_ID));
        return assertInstanceOf(Result.Found.class, result).details();
    }

    @Test
    public void providerSeesTheClientEmailAndTheExactAddress() {
        // Given
        givenAServiceIn(ServiceStatus.CONFIRMED);
        givenBothAccountsExist();

        // When
        var details = whenQueriedBy(JORGE_ID);

        // Then
        assertEquals(ANDREA_EMAIL, details.clientEmail());
        assertEquals(ADDRESS, details.addressDetail());
        assertEquals(JORGE_EMAIL, details.providerEmail());
        assertEquals("SOL-0217", details.requestNumber());
        assertEquals("Cartago", details.provinceName());
        assertEquals("Paraíso", details.cantonName());
        assertEquals(FEE, details.finalFee());
        assertEquals("CONFIRMED", details.status());
    }

    @Test
    public void clientSeesOnlyTheProviderEmail() {
        // Given
        givenAServiceIn(ServiceStatus.ON_THE_WAY);
        givenBothAccountsExist();

        // When
        var details = whenQueriedBy(ANDREA_ID);

        // Then
        assertEquals(JORGE_EMAIL, details.providerEmail());
        assertNull(details.clientEmail());
        assertNull(details.addressDetail());
        assertEquals("ON_THE_WAY", details.status());
    }

    @Test
    public void allowedNextStatusIsTheNextOneInTheSequence() {
        // Given
        givenAServiceIn(ServiceStatus.IN_PROGRESS);
        givenBothAccountsExist();

        // When
        var details = whenQueriedBy(JORGE_ID);

        // Then
        assertEquals("COMPLETED", details.allowedNextStatus());
    }

    @Test
    public void completedServiceHasNoNextStatus() {
        // Given
        givenAServiceIn(ServiceStatus.COMPLETED);
        givenBothAccountsExist();

        // When
        var details = whenQueriedBy(ANDREA_ID);

        // Then
        assertEquals("COMPLETED", details.status());
        assertNull(details.allowedNextStatus());
    }

    @Test
    public void strangerGetsServiceNotFound() {
        // Given
        givenAServiceIn(ServiceStatus.CONFIRMED);

        // When
        var result = query.query(new GetServiceTrackingQuery.Query(STRANGER_ID, SERVICE_ID));

        // Then
        assertEquals(new Result.ServiceNotFound(), result);
        verifyNoInteractions(userAccountRepository);
    }

    @Test
    public void unknownServiceIsNotFound() {
        // Given
        when(serviceRepository.findById(SERVICE_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(new GetServiceTrackingQuery.Query(JORGE_ID, SERVICE_ID));

        // Then
        assertEquals(new Result.ServiceNotFound(), result);
    }
}
