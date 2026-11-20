package cr.ac.ucr.chambapp.tests.handlers.queries.health;

import cr.ac.ucr.chambapp.handlers.queries.health.GetHealthQuery;
import cr.ac.ucr.chambapp.handlers.queries.health.impl.GetHealthQueryImpl;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetHealthQueryTests {

    private static final long INITIAL_CATEGORIES = 3L;

    @Mock
    private ServiceCategoryRepository repository;
    @InjectMocks
    private GetHealthQueryImpl getHealthQuery;

    @Test
    public void getHealthShouldReportActiveCategories() {
        // Given
        when(repository.countByActiveTrue()).thenReturn(INITIAL_CATEGORIES);

        // When
        var result = getHealthQuery.query();

        // Then
        assertEquals(new GetHealthQuery.Result.Available(INITIAL_CATEGORIES), result);
    }
}
