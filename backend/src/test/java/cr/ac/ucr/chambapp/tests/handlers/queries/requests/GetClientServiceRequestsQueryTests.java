package cr.ac.ucr.chambapp.tests.handlers.queries.requests;

import cr.ac.ucr.chambapp.handlers.queries.requests.GetClientServiceRequestsQuery;
import cr.ac.ucr.chambapp.handlers.queries.requests.impl.GetClientServiceRequestsQueryImpl;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetClientServiceRequestsQueryTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(25000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(50000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);

    @Mock
    private ServiceRequestRepository repository;
    @InjectMocks
    private GetClientServiceRequestsQueryImpl query;

    private ServiceRequestEntity request(String number, String canton) {
        return new ServiceRequestEntity(number, CLIENT_ID,
                new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), canton), "Centro", "Traslado de un sofá");
    }

    @Test
    public void returnsOnlyTheClientRequestsMostRecentFirst() {
        // Given
        when(repository.findAllByClientIdOrderByCreatedAtDesc(CLIENT_ID)).thenReturn(List.of(
                request("SOL-0002", "Paraíso"), request("SOL-0001", "Turrialba")));

        // When
        var result = query.query(CLIENT_ID);

        // Then
        var found = (GetClientServiceRequestsQuery.Result.Found) result;
        assertEquals(List.of("SOL-0002", "SOL-0001"), found.requests().stream()
                .map(GetClientServiceRequestsQuery.ServiceRequestItem::requestNumber).toList());
        var first = found.requests().get(0);
        assertEquals("Flete", first.categoryName());
        assertEquals("Cartago", first.provinceName());
        assertEquals("Paraíso", first.cantonName());
        assertEquals("PENDING", first.status());
        assertEquals(MIN_FEE, first.minFee());
        assertEquals(MAX_FEE, first.maxFee());
    }

    @Test
    public void returnsEmptyListWhenTheClientHasNoRequests() {
        // Given
        when(repository.findAllByClientIdOrderByCreatedAtDesc(CLIENT_ID)).thenReturn(List.of());

        // When
        var result = query.query(CLIENT_ID);

        // Then
        assertEquals(new GetClientServiceRequestsQuery.Result.Found(List.of()), result);
    }
}
