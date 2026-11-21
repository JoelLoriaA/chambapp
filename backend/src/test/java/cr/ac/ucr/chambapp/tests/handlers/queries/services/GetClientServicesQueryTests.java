package cr.ac.ucr.chambapp.tests.handlers.queries.services;

import cr.ac.ucr.chambapp.handlers.queries.services.GetClientServicesQuery;
import cr.ac.ucr.chambapp.handlers.queries.services.GetClientServicesQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.services.impl.GetClientServicesQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetClientServicesQueryTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID JORGE_ID = UUID.randomUUID();
    private static final UUID LUIS_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal JORGE_FEE = BigDecimal.valueOf(30000);
    private static final BigDecimal LUIS_FEE = BigDecimal.valueOf(28000);

    @Mock
    private ServiceRepository serviceRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetClientServicesQueryImpl query;

    private ServiceEntity service(String requestNumber, UUID providerId, BigDecimal fee) {
        var request = new ServiceRequestEntity(requestNumber, CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"),
                "Frente a la iglesia", "Fuga de agua");
        return new ServiceEntity(request, CLIENT_ID, providerId, fee);
    }

    private UserAccountEntity provider(UUID id, String email) {
        var account = new UserAccountEntity(email, "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    @Test
    public void returnsOnlyTheAccountsServicesMostRecentFirst() {
        // Given
        when(serviceRepository.findAllByClientIdOrderByCreatedAtDesc(CLIENT_ID)).thenReturn(List.of(
                service("SOL-0218", LUIS_ID, LUIS_FEE), service("SOL-0217", JORGE_ID, JORGE_FEE)));
        when(userAccountRepository.findAllById(List.of(LUIS_ID, JORGE_ID))).thenReturn(List.of(
                provider(JORGE_ID, "jorge.brenes@correo.cr"), provider(LUIS_ID, "luis.mora@correo.cr")));

        // When
        var result = query.query(CLIENT_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals(List.of("SOL-0218", "SOL-0217"), found.services().stream()
                .map(GetClientServicesQuery.ClientServiceItem::requestNumber).toList());
        assertEquals(List.of("luis.mora@correo.cr", "jorge.brenes@correo.cr"), found.services().stream()
                .map(GetClientServicesQuery.ClientServiceItem::providerEmail).toList());
        assertEquals(List.of(LUIS_FEE, JORGE_FEE), found.services().stream()
                .map(GetClientServicesQuery.ClientServiceItem::finalFee).toList());
        assertEquals("CONFIRMED", found.services().get(0).status());
        assertEquals("Paraíso", found.services().get(0).cantonName());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoServices() {
        // Given
        when(serviceRepository.findAllByClientIdOrderByCreatedAtDesc(CLIENT_ID)).thenReturn(List.of());

        // When
        var result = query.query(CLIENT_ID);

        // Then
        assertTrue(assertInstanceOf(Result.Found.class, result).services().isEmpty());
    }
}
