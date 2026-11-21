package cr.ac.ucr.chambapp.tests.handlers.commands.requests;

import cr.ac.ucr.chambapp.handlers.commands.requests.CreateServiceRequestHandler;
import cr.ac.ucr.chambapp.handlers.commands.requests.CreateServiceRequestHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.requests.impl.CreateServiceRequestHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.PaymentMethod;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.CantonRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceCategoryRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateServiceRequestHandlerTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID CATEGORY_ID = UUID.randomUUID();
    private static final UUID CANTON_ID = UUID.randomUUID();
    private static final String ADDRESS = "Turrialba centro";
    private static final String DESCRIPTION = "Traslado de un sofá y una refrigeradora";
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(25000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(50000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);
    private static final BigDecimal CHANGED_MIN_FEE = BigDecimal.valueOf(30000);
    private static final long NEXT_NUMBER = 245L;

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceCategoryRepository categoryRepository;
    @Mock
    private CantonRepository cantonRepository;
    @InjectMocks
    private CreateServiceRequestHandlerImpl handler;

    private ServiceCategoryEntity givenAnActiveCategory() {
        var category = new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION);
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.of(category));
        return category;
    }

    private void givenACanton() {
        var canton = new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba");
        when(cantonRepository.findById(CANTON_ID)).thenReturn(Optional.of(canton));
    }

    private void givenSaveSucceeds() {
        when(requestRepository.nextRequestNumber()).thenReturn(NEXT_NUMBER);
        when(requestRepository.save(any(ServiceRequestEntity.class))).thenAnswer(call -> call.getArgument(0));
    }

    private Result whenCreating(UUID categoryId, UUID cantonId, String address, String description) {
        return handler.handle(new CreateServiceRequestHandler.Command(CLIENT_ID, categoryId, cantonId, address,
                description));
    }

    private ServiceRequestEntity savedRequest() {
        var saved = ArgumentCaptor.forClass(ServiceRequestEntity.class);
        verify(requestRepository).save(saved.capture());
        return saved.getValue();
    }

    @Test
    public void validRequestIsSavedPendingWithCashAndRangeSnapshot() {
        // Given
        givenAnActiveCategory();
        givenACanton();
        givenSaveSucceeds();

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, DESCRIPTION);

        // Then
        var created = assertInstanceOf(Result.Created.class, result);
        assertEquals("SOL-0245", created.requestNumber());
        assertEquals("PENDING", created.status());
        assertEquals("Flete", created.categoryName());
        assertEquals("Cartago", created.provinceName());
        assertEquals("Turrialba", created.cantonName());
        assertEquals(MIN_FEE, created.minFee());
        assertEquals(MAX_FEE, created.maxFee());
        var saved = savedRequest();
        assertEquals(RequestStatus.PENDING, saved.getStatus());
        assertEquals(PaymentMethod.CASH, saved.getPaymentMethod());
        assertEquals(CLIENT_ID, saved.getClientId());
        assertEquals(COMMISSION, saved.getCommissionPercentage());
    }

    @Test
    public void textsAreStripped() {
        // Given
        givenAnActiveCategory();
        givenACanton();
        givenSaveSucceeds();

        // When
        whenCreating(CATEGORY_ID, CANTON_ID, "  " + ADDRESS + " ", " " + DESCRIPTION + "  ");

        // Then
        var saved = savedRequest();
        assertEquals(ADDRESS, saved.getAddressDetail());
        assertEquals(DESCRIPTION, saved.getDescription());
    }

    @Test
    public void requestKeepsTheRangeEvenIfTheCategoryChangesLater() {
        // Given
        var category = givenAnActiveCategory();
        givenACanton();
        givenSaveSucceeds();

        // When
        whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, DESCRIPTION);
        ReflectionTestUtils.setField(category, "minFee", CHANGED_MIN_FEE);

        // Then
        assertEquals(MIN_FEE, savedRequest().getMinFee());
    }

    @Test
    public void missingCategoryIsRejectedNamingTheField() {
        // When
        var result = whenCreating(null, CANTON_ID, ADDRESS, DESCRIPTION);

        // Then
        assertEquals(new Result.MissingField("categoryId"), result);
        verifyNothingWasSaved();
    }

    @Test
    public void missingCantonIsRejectedNamingTheField() {
        // When
        var result = whenCreating(CATEGORY_ID, null, ADDRESS, DESCRIPTION);

        // Then
        assertEquals(new Result.MissingField("cantonId"), result);
        verifyNothingWasSaved();
    }

    @ParameterizedTest
    @CsvSource(value = {"NULL", "''", "'   '"}, nullValues = "NULL")
    public void missingAddressDetailIsRejected(String address) {
        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, address, DESCRIPTION);

        // Then
        assertEquals(new Result.MissingField("addressDetail"), result);
        verifyNothingWasSaved();
    }

    @ParameterizedTest
    @CsvSource(value = {"NULL", "''", "'   '"}, nullValues = "NULL")
    public void missingDescriptionIsRejectedNamingTheField(String description) {
        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, description);

        // Then
        assertEquals(new Result.MissingField("description"), result);
        verifyNothingWasSaved();
    }

    @ParameterizedTest
    @CsvSource({
        "200, true",
        "201, false"
    })
    public void addressDetailIsLimitedToTwoHundredCharacters(int length, boolean accepted) {
        // Given
        if (accepted) {
            givenAnActiveCategory();
            givenACanton();
            givenSaveSucceeds();
        }

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, "a".repeat(length), DESCRIPTION);

        // Then
        assertEquals(accepted, result instanceof Result.Created);
        if (!accepted) {
            assertEquals(new Result.AddressTooLong(), result);
            verifyNothingWasSaved();
        }
    }

    @ParameterizedTest
    @CsvSource({
        "500, true",
        "501, false"
    })
    public void descriptionIsLimitedToFiveHundredCharacters(int length, boolean accepted) {
        // Given
        if (accepted) {
            givenAnActiveCategory();
            givenACanton();
            givenSaveSucceeds();
        }

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, "a".repeat(length));

        // Then
        assertEquals(accepted, result instanceof Result.Created);
        if (!accepted) {
            assertEquals(new Result.DescriptionTooLong(), result);
            verifyNothingWasSaved();
        }
    }

    @Test
    public void inactiveCategoryIsRejected() {
        // Given
        var category = givenAnActiveCategory();
        ReflectionTestUtils.setField(category, "active", false);

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, DESCRIPTION);

        // Then
        assertEquals(new Result.CategoryUnavailable(), result);
        verify(requestRepository, never()).save(any());
    }

    @Test
    public void unknownCategoryIsRejected() {
        // Given
        when(categoryRepository.findById(CATEGORY_ID)).thenReturn(Optional.empty());

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, DESCRIPTION);

        // Then
        assertEquals(new Result.CategoryUnavailable(), result);
        verify(requestRepository, never()).save(any());
    }

    @Test
    public void unknownCantonIsRejected() {
        // Given
        givenAnActiveCategory();
        when(cantonRepository.findById(CANTON_ID)).thenReturn(Optional.empty());

        // When
        var result = whenCreating(CATEGORY_ID, CANTON_ID, ADDRESS, DESCRIPTION);

        // Then
        assertEquals(new Result.InvalidLocation(), result);
        verify(requestRepository, never()).save(any());
    }

    private void verifyNothingWasSaved() {
        verify(requestRepository, never()).save(any());
        verifyNoInteractions(categoryRepository, cantonRepository);
    }
}
