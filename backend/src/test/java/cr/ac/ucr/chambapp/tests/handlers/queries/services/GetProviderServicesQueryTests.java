package cr.ac.ucr.chambapp.tests.handlers.queries.services;

import cr.ac.ucr.chambapp.handlers.queries.services.GetProviderServicesQuery;
import cr.ac.ucr.chambapp.handlers.queries.services.GetProviderServicesQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.services.impl.GetProviderServicesQueryImpl;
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
public class GetProviderServicesQueryTests {

    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final UUID ANDREA_ID = UUID.randomUUID();
    private static final UUID CARLOS_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal FEE = BigDecimal.valueOf(30000);
    private static final String ADDRESS = "Frente a la iglesia de Paraíso";

    @Mock
    private ServiceRepository serviceRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetProviderServicesQueryImpl query;

    private ServiceEntity service(String requestNumber, UUID clientId) {
        var request = new ServiceRequestEntity(requestNumber, clientId,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"), ADDRESS, "Fuga de agua");
        return new ServiceEntity(request, clientId, PROVIDER_ID, FEE);
    }

    private UserAccountEntity client(UUID id, String email) {
        var account = new UserAccountEntity(email, "hash", UserRole.CLIENT);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    @Test
    public void returnsOnlyTheAccountsServicesMostRecentFirst() {
        // Given
        when(serviceRepository.findAllByProviderIdOrderByCreatedAtDesc(PROVIDER_ID)).thenReturn(List.of(
                service("SOL-0218", CARLOS_ID), service("SOL-0217", ANDREA_ID)));
        when(userAccountRepository.findAllById(List.of(CARLOS_ID, ANDREA_ID))).thenReturn(List.of(
                client(ANDREA_ID, "andrea.chaves@correo.cr"), client(CARLOS_ID, "carlos.mora@correo.cr")));

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals(List.of("SOL-0218", "SOL-0217"), found.services().stream()
                .map(GetProviderServicesQuery.ProviderServiceItem::requestNumber).toList());
        assertEquals(FEE, found.services().get(0).finalFee());
        assertEquals("CONFIRMED", found.services().get(0).status());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoServices() {
        // Given
        when(serviceRepository.findAllByProviderIdOrderByCreatedAtDesc(PROVIDER_ID)).thenReturn(List.of());

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        assertTrue(assertInstanceOf(Result.Found.class, result).services().isEmpty());
    }

    @Test
    public void includesTheExactAddressAndTheClientEmail() {
        // Given
        when(serviceRepository.findAllByProviderIdOrderByCreatedAtDesc(PROVIDER_ID))
                .thenReturn(List.of(service("SOL-0217", ANDREA_ID)));
        when(userAccountRepository.findAllById(List.of(ANDREA_ID)))
                .thenReturn(List.of(client(ANDREA_ID, "andrea.chaves@correo.cr")));

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var item = assertInstanceOf(Result.Found.class, result).services().get(0);
        assertEquals(ADDRESS, item.addressDetail());
        assertEquals("Fuga de agua", item.description());
        assertEquals("Paraíso", item.cantonName());
        assertEquals("Cartago", item.provinceName());
        assertEquals("andrea.chaves@correo.cr", item.clientEmail());
    }
}
