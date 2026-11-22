package cr.ac.ucr.chambapp.tests.handlers.commands.categories;

import cr.ac.ucr.chambapp.handlers.commands.categories.CreateServiceCategoryHandler;
import cr.ac.ucr.chambapp.handlers.commands.categories.CreateServiceCategoryHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.categories.impl.CreateServiceCategoryHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateServiceCategoryHandlerTests {

    private static final String NAME = "Mudanza local";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(30000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(60000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);
    private static final BigDecimal LOWER_FEE = BigDecimal.valueOf(15000);
    private static final BigDecimal UPPER_FEE = BigDecimal.valueOf(35000);
    private static final BigDecimal TOO_HIGH_FEE = BigDecimal.valueOf(40000);
    private static final BigDecimal COMMISSION_ABOVE_LIMIT = BigDecimal.valueOf(120);

    @Mock
    private ServiceCategoryRepository repository;
    @InjectMocks
    private CreateServiceCategoryHandlerImpl handler;

    private void givenSaveReturnsItsArgument() {
        when(repository.save(any(ServiceCategoryEntity.class))).thenAnswer(call -> call.getArgument(0));
    }

    private Result whenCreating(String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commission) {
        return handler.handle(new CreateServiceCategoryHandler.Command(name, minFee, maxFee, commission));
    }

    @Test
    public void validCategoryIsSavedActiveAndReturned() {
        // Given
        givenSaveReturnsItsArgument();

        // When
        var result = whenCreating("Desatoro de cañerías", LOWER_FEE, UPPER_FEE, COMMISSION);

        // Then
        var created = assertInstanceOf(Result.Created.class, result);
        assertEquals("Desatoro de cañerías", created.name());
        assertEquals(LOWER_FEE, created.minFee());
        assertEquals(UPPER_FEE, created.maxFee());
        assertEquals(COMMISSION, created.commissionPercentage());
        assertTrue(created.active());
        verify(repository).save(any(ServiceCategoryEntity.class));
    }

    @Test
    public void surroundingSpacesAreRemovedFromTheName() {
        // Given
        givenSaveReturnsItsArgument();

        // When
        whenCreating("  " + NAME + " ", MIN_FEE, MAX_FEE, COMMISSION);

        // Then
        var saved = ArgumentCaptor.forClass(ServiceCategoryEntity.class);
        verify(repository).save(saved.capture());
        assertEquals(NAME, saved.getValue().getName());
    }

    @Test
    public void maxFeeLowerThanMinFeeIsRejected() {
        // When
        var result = whenCreating(NAME, TOO_HIGH_FEE, MIN_FEE, COMMISSION);

        // Then
        assertEquals(new Result.InvalidFeeRange(), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void minFeeZeroIsRejected() {
        // When
        var result = whenCreating(NAME, BigDecimal.ZERO, MAX_FEE, COMMISSION);

        // Then
        assertEquals(new Result.InvalidMinFee(), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void commissionAboveOneHundredIsRejected() {
        // When
        var result = whenCreating(NAME, MIN_FEE, MAX_FEE, COMMISSION_ABOVE_LIMIT);

        // Then
        assertEquals(new Result.CommissionOutOfRange(), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void missingMaxFeeIsRejectedNamingTheField() {
        // When
        var result = whenCreating(NAME, MIN_FEE, null, COMMISSION);

        // Then
        assertEquals(new Result.MissingField("maxFee"), result);
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource(value = {
        "NULL, 30000, 60000, 12, name",
        "'', 30000, 60000, 12, name",
        "'   ', 30000, 60000, 12, name",
        "Mudanza local, NULL, 60000, 12, minFee",
        "Mudanza local, 30000, NULL, 12, maxFee",
        "Mudanza local, 30000, 60000, NULL, commissionPercentage"
    }, nullValues = "NULL")
    public void missingDataIsRejectedNamingTheField(String name, BigDecimal minFee, BigDecimal maxFee,
                                                    BigDecimal commission, String field) {
        // When
        var result = whenCreating(name, minFee, maxFee, commission);

        // Then
        assertEquals(new Result.MissingField(field), result);
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
        "80, true",
        "81, false"
    })
    public void nameLengthIsLimitedToEightyCharacters(int length, boolean accepted) {
        // Given
        if (accepted) {
            givenSaveReturnsItsArgument();
        }

        // When
        var result = whenCreating("a".repeat(length), MIN_FEE, MAX_FEE, COMMISSION);

        // Then
        assertEquals(accepted, result instanceof Result.Created);
        if (!accepted) {
            assertEquals(new Result.NameTooLong(), result);
            verify(repository, never()).save(any());
        }
    }

    @ParameterizedTest
    @CsvSource({
        "35000, true",
        "35000.50, true",
        "35000.500, true",
        "35000.555, false",
        "35000.001, false"
    })
    public void feesAdmitAtMostTwoDecimals(BigDecimal maxFee, boolean accepted) {
        // Given
        if (accepted) {
            givenSaveReturnsItsArgument();
        }

        // When
        var result = whenCreating(NAME, MIN_FEE, MAX_FEE.add(maxFee), COMMISSION);

        // Then
        assertEquals(accepted, result instanceof Result.Created);
        if (!accepted) {
            assertEquals(new Result.TooManyDecimals(), result);
            verify(repository, never()).save(any());
        }
    }

    @Test
    public void commissionWithMoreThanTwoDecimalsIsRejected() {
        // When
        var result = whenCreating(NAME, MIN_FEE, MAX_FEE, new BigDecimal("12.345"));

        // Then
        assertEquals(new Result.TooManyDecimals(), result);
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
        "0, true",
        "100, true",
        "100.01, false",
        "-1, false"
    })
    public void commissionMustBeBetweenZeroAndOneHundred(BigDecimal commission, boolean accepted) {
        // Given
        if (accepted) {
            givenSaveReturnsItsArgument();
        }

        // When
        var result = whenCreating(NAME, MIN_FEE, MAX_FEE, commission);

        // Then
        assertEquals(accepted, result instanceof Result.Created);
        if (!accepted) {
            assertEquals(new Result.CommissionOutOfRange(), result);
            verify(repository, never()).save(any());
        }
    }

    @Test
    public void maxFeeEqualToMinFeeIsAccepted() {
        // Given
        givenSaveReturnsItsArgument();

        // When
        var result = whenCreating(NAME, MIN_FEE, MIN_FEE, COMMISSION);

        // Then
        assertInstanceOf(Result.Created.class, result);
    }

    @Test
    public void duplicateNameIsRejectedWithoutSaving() {
        // Given
        when(repository.existsByNameIgnoreCase("Flete")).thenReturn(true);

        // When
        var result = whenCreating("Flete", MIN_FEE, MAX_FEE, BigDecimal.TEN);

        // Then
        assertEquals(new Result.DuplicateName("Flete"), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void duplicateCheckUsesTheNameWithoutSurroundingSpaces() {
        // Given
        when(repository.existsByNameIgnoreCase("Flete")).thenReturn(true);

        // When
        var result = whenCreating(" Flete ", MIN_FEE, MAX_FEE, BigDecimal.TEN);

        // Then
        assertEquals(new Result.DuplicateName("Flete"), result);
        verify(repository).existsByNameIgnoreCase("Flete");
    }
}
