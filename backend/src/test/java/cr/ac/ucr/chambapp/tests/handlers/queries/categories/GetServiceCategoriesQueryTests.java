package cr.ac.ucr.chambapp.tests.handlers.queries.categories;

import cr.ac.ucr.chambapp.handlers.queries.categories.GetServiceCategoriesQuery;
import cr.ac.ucr.chambapp.handlers.queries.categories.impl.GetServiceCategoriesQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetServiceCategoriesQueryTests {

    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(25000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(50000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);

    @Mock
    private ServiceCategoryRepository repository;
    @InjectMocks
    private GetServiceCategoriesQueryImpl getServiceCategoriesQuery;

    private ServiceCategoryEntity category(String name) {
        return new ServiceCategoryEntity(name, MIN_FEE, MAX_FEE, COMMISSION);
    }

    @Test
    public void returnsAllCategoriesWithTheirStateInRepositoryOrder() {
        // Given
        var inactive = category("Mudanza local");
        ReflectionTestUtils.setField(inactive, "active", false);
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(
                category("Flete"), category("Limpieza de tanque séptico"), inactive,
                category("Reparación de urgencia")));

        // When
        var result = getServiceCategoriesQuery.query();

        // Then
        var found = (GetServiceCategoriesQuery.Result.Found) result;
        assertEquals(List.of("Flete", "Limpieza de tanque séptico", "Mudanza local", "Reparación de urgencia"),
                found.categories().stream().map(GetServiceCategoriesQuery.ServiceCategory::name).toList());
        assertTrue(found.categories().get(0).active());
        assertFalse(found.categories().get(2).active());
        assertEquals(MIN_FEE, found.categories().get(0).minFee());
        assertEquals(MAX_FEE, found.categories().get(0).maxFee());
        assertEquals(COMMISSION, found.categories().get(0).commissionPercentage());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoCategories() {
        // Given
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of());

        // When
        var result = getServiceCategoriesQuery.query();

        // Then
        assertEquals(new GetServiceCategoriesQuery.Result.Found(List.of()), result);
    }
}
