package cr.ac.ucr.chambapp.tests.handlers.queries.availablerequests;

import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestsQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.impl.GetAvailableServiceRequestsQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetAvailableServiceRequestsQueryTests {

    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);

    @Mock
    private ServiceRequestRepository requestRepository;
    @InjectMocks
    private GetAvailableServiceRequestsQueryImpl query;

    @Test
    public void returnsTheRepositoryRowsWithZoneAndFeeRange() {
        // Given
        var request = new ServiceRequestEntity("SOL-0300", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba"),
                "Barrio San Cayetano", "Fuga de agua en la tubería del baño");
        when(requestRepository.findAvailableForProvider(PROVIDER_ID)).thenReturn(List.of(request));

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals(1, found.requests().size());
        var item = found.requests().get(0);
        assertEquals("SOL-0300", item.requestNumber());
        assertEquals("Reparación de urgencia", item.categoryName());
        assertEquals("Cartago", item.provinceName());
        assertEquals("Turrialba", item.cantonName());
        assertEquals("Fuga de agua en la tubería del baño", item.description());
        assertEquals(MIN_FEE, item.minFee());
        assertEquals(MAX_FEE, item.maxFee());
    }

    @Test
    public void returnsEmptyListWhenNothingIsAvailable() {
        // Given
        when(requestRepository.findAvailableForProvider(PROVIDER_ID)).thenReturn(List.of());

        // When
        var result = query.query(PROVIDER_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertTrue(found.requests().isEmpty());
    }

    @Test
    public void itemNeverExposesTheAddressDetail() {
        // Given
        var request = new ServiceRequestEntity("SOL-0301", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"),
                "Frente a la iglesia", "Fuga de agua");
        when(requestRepository.findAvailableForProvider(PROVIDER_ID)).thenReturn(List.of(request));

        // When
        var found = assertInstanceOf(Result.Found.class, query.query(PROVIDER_ID));

        // Then
        var item = found.requests().get(0);
        assertEquals("Paraíso", item.cantonName());
        assertEquals("Cartago", item.provinceName());
        assertTrue(!item.toString().contains("Frente a la iglesia"));
    }
}
