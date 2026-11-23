package cr.ac.ucr.chambapp.tests.handlers.commands.categories;

import cr.ac.ucr.chambapp.handlers.commands.categories.DeactivateServiceCategoryHandler;
import cr.ac.ucr.chambapp.handlers.commands.categories.DeactivateServiceCategoryHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.categories.impl.DeactivateServiceCategoryHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DeactivateServiceCategoryHandlerTests {

    private static final UUID CATEGORY_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(15000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(35000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);

    @Mock
    private ServiceCategoryRepository categoryRepository;
    @Mock
    private ServiceRequestRepository requestRepository;
    @InjectMocks
    private DeactivateServiceCategoryHandlerImpl handler;

    private ServiceCategoryEntity givenAnActiveCategory() {
        var category = new ServiceCategoryEntity("Desatoro de cañerías", MIN_FEE, MAX_FEE, COMMISSION);
        ReflectionTestUtils.setField(category, "id", CATEGORY_ID);
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
        return category;
    }

    private Result whenDeactivating() {
        return handler.handle(new DeactivateServiceCategoryHandler.Command(CATEGORY_ID));
    }

    @Test
    public void activeCategoryIsMarkedInactive() {
        // Given
        var category = givenAnActiveCategory();
        when(categoryRepository.save(category)).thenReturn(category);
        when(requestRepository.countByCategoryIdAndStatus(CATEGORY_ID, RequestStatus.PENDING)).thenReturn(1L);

        // When
        var result = whenDeactivating();

        // Then
        var deactivated = assertInstanceOf(Result.Deactivated.class, result);
        assertEquals(CATEGORY_ID, deactivated.id());
        assertEquals("Desatoro de cañerías", deactivated.name());
        assertFalse(deactivated.active());
        assertEquals(1L, deactivated.pendingRequestCount());
        assertFalse(category.isActive());
        verify(categoryRepository).save(category);
    }

    @Test
    public void deactivationKeepsTheCategoryValues() {
        // Given
        var category = givenAnActiveCategory();
        when(categoryRepository.save(category)).thenReturn(category);

        // When
        var result = whenDeactivating();

        // Then
        var deactivated = assertInstanceOf(Result.Deactivated.class, result);
        assertEquals(MIN_FEE, deactivated.minFee());
        assertEquals(MAX_FEE, deactivated.maxFee());
        assertEquals(COMMISSION, deactivated.commissionPercentage());
        assertEquals(0L, deactivated.pendingRequestCount());
    }

    @Test
    public void alreadyInactiveCategoryIsRejected() {
        // Given
        var category = givenAnActiveCategory();
        category.deactivate();

        // When
        var result = whenDeactivating();

        // Then
        assertEquals(new Result.AlreadyInactive(), result);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    public void unknownCategoryIsNotFound() {
        // Given
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.empty());

        // When
        var result = whenDeactivating();

        // Then
        assertEquals(new Result.NotFound(), result);
        verify(categoryRepository, never()).save(any());
    }
}
