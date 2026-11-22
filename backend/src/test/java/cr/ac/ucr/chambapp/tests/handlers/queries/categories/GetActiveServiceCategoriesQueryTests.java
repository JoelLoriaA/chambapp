package cr.ac.ucr.chambapp.tests.handlers.queries.categories;

import cr.ac.ucr.chambapp.handlers.queries.categories.GetActiveServiceCategoriesQuery;
import cr.ac.ucr.chambapp.handlers.queries.categories.impl.GetActiveServiceCategoriesQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetActiveServiceCategoriesQueryTests {

    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(25000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(50000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);

    @Mock
    private ServiceCategoryRepository repository;
    @InjectMocks
    private GetActiveServiceCategoriesQueryImpl query;

    @Test
    public void returnsTheActiveCategoriesInRepositoryOrderWithTheirFeeRange() {
        // Given
        when(repository.findAllByActiveTrueOrderByNameAsc()).thenReturn(List.of(
                new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION),
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION)));

        // When
        var result = query.query();

        // Then
        var found = (GetActiveServiceCategoriesQuery.Result.Found) result;
        assertEquals(List.of("Flete", "Reparación de urgencia"), found.categories().stream()
                .map(GetActiveServiceCategoriesQuery.ActiveCategory::name).toList());
        assertEquals(MIN_FEE, found.categories().get(0).minFee());
        assertEquals(MAX_FEE, found.categories().get(0).maxFee());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoActiveCategories() {
        // Given
        when(repository.findAllByActiveTrueOrderByNameAsc()).thenReturn(List.of());

        // When
        var result = query.query();

        // Then
        assertEquals(new GetActiveServiceCategoriesQuery.Result.Found(List.of()), result);
    }
}
