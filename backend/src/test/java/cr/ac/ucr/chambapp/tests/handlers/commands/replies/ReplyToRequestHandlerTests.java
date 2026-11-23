package cr.ac.ucr.chambapp.tests.handlers.commands.replies;

import cr.ac.ucr.chambapp.handlers.commands.replies.ReplyToRequestHandler;
import cr.ac.ucr.chambapp.handlers.commands.replies.ReplyToRequestHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.replies.impl.ReplyToRequestHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestDismissalRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReplyToRequestHandlerTests {

    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal VALID_FEE = BigDecimal.valueOf(30000);
    private static final BigDecimal FEE_ABOVE_MAXIMUM = BigDecimal.valueOf(50000);
    private static final BigDecimal FEE_BELOW_MINIMUM = BigDecimal.valueOf(15000);
    private static final BigDecimal FEE_WITH_DECIMALS = new BigDecimal("30000.50");
    private static final BigDecimal FEE_WITH_TRAILING_ZEROS = new BigDecimal("30000.00");
    private static final BigDecimal NEW_CATEGORY_MIN_FEE = BigDecimal.valueOf(40000);
    private static final BigDecimal NEW_CATEGORY_MAX_FEE = BigDecimal.valueOf(60000);

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceRequestReplyRepository replyRepository;
    @Mock
    private ServiceRequestDismissalRepository dismissalRepository;
    @Mock
    private ProviderProfileRepository profileRepository;
    @InjectMocks
    private ReplyToRequestHandlerImpl handler;

    private ServiceRequestEntity givenAPendingRequest() {
        return givenAPendingRequest(new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE,
                COMMISSION));
    }

    private ServiceRequestEntity givenAPendingRequest(ServiceCategoryEntity category) {
        var request = new ServiceRequestEntity("SOL-0300", CLIENT_ID, category,
                new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba"),
                "Barrio San Cayetano", "Fuga de agua en la tubería del baño");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        when(requestRepository.findWithLockById(REQUEST_ID)).thenReturn(Optional.of(request));
        lenient().when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any()))
                .thenReturn(true);
        return request;
    }

    private void givenNoPreviousReplyNorDismissal() {
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);
    }

    private Result whenReplying(BigDecimal fee) {
        return handler.handle(new ReplyToRequestHandler.Command(PROVIDER_ID, REQUEST_ID, fee));
    }

    private void thenNothingWasSaved() {
        verify(replyRepository, never()).save(any());
        verify(requestRepository, never()).save(any());
    }

    @Test
    public void replySavesAPendingReplyWithTheProposedFee() {
        // Given
        var request = givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        var result = whenReplying(VALID_FEE);

        // Then
        var replied = assertInstanceOf(Result.Replied.class, result);
        assertEquals("PENDING", replied.status());
        assertEquals(VALID_FEE, replied.proposedFee());
        var captor = ArgumentCaptor.forClass(ServiceRequestReplyEntity.class);
        verify(replyRepository).save(captor.capture());
        assertEquals(PROVIDER_ID, captor.getValue().getProviderId());
        assertEquals(VALID_FEE, captor.getValue().getProposedFee());
        assertEquals(request, captor.getValue().getRequest());
    }

    @Test
    public void replyDoesNotChangeTheRequestStatus() {
        // Given
        var request = givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        whenReplying(VALID_FEE);

        // Then
        assertEquals(RequestStatus.PENDING, request.getStatus());
        verify(requestRepository, never()).save(any());
    }

    @Test
    public void feeEqualToTheMinimumIsAccepted() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        var result = whenReplying(MIN_FEE);

        // Then
        assertInstanceOf(Result.Replied.class, result);
    }

    @Test
    public void feeEqualToTheMaximumIsAccepted() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        var result = whenReplying(MAX_FEE);

        // Then
        assertInstanceOf(Result.Replied.class, result);
    }

    @Test
    public void wholeFeeWithTrailingZerosIsAccepted() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        var result = whenReplying(FEE_WITH_TRAILING_ZEROS);

        // Then
        assertInstanceOf(Result.Replied.class, result);
    }

    @Test
    public void missingFeeIsRejectedNamingTheField() {
        // When
        var result = whenReplying(null);

        // Then
        assertEquals(new Result.MissingField("proposedFee"), result);
        verifyNoInteractions(requestRepository, replyRepository, dismissalRepository);
    }

    @Test
    public void feeWithDecimalsIsRejectedAndSavesNothing() {
        // When
        var result = whenReplying(FEE_WITH_DECIMALS);

        // Then
        assertEquals(new Result.FeeNotWholeAmount(), result);
        verifyNoInteractions(requestRepository, replyRepository, dismissalRepository);
    }

    @Test
    public void feeAboveTheMaximumIsRejectedWithTheRange() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();

        // When
        var result = whenReplying(FEE_ABOVE_MAXIMUM);

        // Then
        assertEquals(new Result.FeeOutOfRange(MIN_FEE, MAX_FEE), result);
        thenNothingWasSaved();
    }

    @Test
    public void feeBelowTheMinimumIsRejectedWithTheRange() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();

        // When
        var result = whenReplying(FEE_BELOW_MINIMUM);

        // Then
        assertEquals(new Result.FeeOutOfRange(MIN_FEE, MAX_FEE), result);
        thenNothingWasSaved();
    }

    @Test
    public void rangeComesFromTheRequestNotFromTheCategory() {
        // Given
        var category = new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION);
        givenAPendingRequest(category);
        ReflectionTestUtils.setField(category, "minFee", NEW_CATEGORY_MIN_FEE);
        ReflectionTestUtils.setField(category, "maxFee", NEW_CATEGORY_MAX_FEE);
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        var result = whenReplying(VALID_FEE);

        // Then
        assertInstanceOf(Result.Replied.class, result);
    }

    @Test
    public void nothingIsSavedWhenTheFeeIsInvalid() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();

        // When
        whenReplying(FEE_ABOVE_MAXIMUM);

        // Then
        thenNothingWasSaved();
    }

    @Test
    public void notPendingRequestIsNotAvailableAndSavesNothing() {
        // Given
        var request = givenAPendingRequest();
        request.hire();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());

        // When
        var hired = whenReplying(VALID_FEE);
        request.cancel();
        var cancelled = whenReplying(VALID_FEE);

        // Then
        assertEquals(new Result.NotAvailable(), hired);
        assertEquals(new Result.NotAvailable(), cancelled);
        thenNothingWasSaved();
    }

    @Test
    public void statusIsCheckedAfterTheLock() {
        // Given
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(replyRepository.save(any(ServiceRequestReplyEntity.class))).then(returnsFirstArg());

        // When
        whenReplying(VALID_FEE);

        // Then
        verify(requestRepository).findWithLockById(REQUEST_ID);
        verify(requestRepository, never()).findById(any());
    }

    @Test
    public void secondReplyOfTheSameProviderIsRejectedAndKeepsTheFirst() {
        // Given
        var request = givenAPendingRequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID))
                .thenReturn(Optional.of(new ServiceRequestReplyEntity(request, PROVIDER_ID, VALID_FEE)));

        // When
        var result = whenReplying(MAX_FEE);

        // Then
        assertEquals(new Result.AlreadyReplied(), result);
        thenNothingWasSaved();
    }

    @Test
    public void replyAfterDismissalIsNotAvailableAndSavesNothing() {
        // Given
        givenAPendingRequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(true);

        // When
        var result = whenReplying(VALID_FEE);

        // Then
        assertEquals(new Result.NotAvailable(), result);
        thenNothingWasSaved();
    }

    @Test
    public void providerThatDoesNotMatchGetsNotAvailableAndSavesNothing() {
        // Given: pending or rejected profile, other category or other canton: the repository says false
        givenAPendingRequest();
        givenNoPreviousReplyNorDismissal();
        when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any())).thenReturn(false);

        // When
        var result = whenReplying(VALID_FEE);

        // Then
        assertEquals(new Result.NotAvailable(), result);
        thenNothingWasSaved();
    }

    @Test
    public void matchIsCheckedAfterAlreadyReplied() {
        // Given
        var request = givenAPendingRequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID))
                .thenReturn(Optional.of(new ServiceRequestReplyEntity(request, PROVIDER_ID, VALID_FEE)));
        lenient().when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any())).thenReturn(false);

        // When
        var result = whenReplying(MAX_FEE);

        // Then: the reply already sent wins over the match, which is not even consulted
        assertEquals(new Result.AlreadyReplied(), result);
        verify(profileRepository, never()).providerMatchesRequest(any(), any(), any());
        thenNothingWasSaved();
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(requestRepository.findWithLockById(REQUEST_ID)).thenReturn(Optional.empty());

        // When
        var result = whenReplying(VALID_FEE);

        // Then
        assertEquals(new Result.RequestNotFound(), result);
        thenNothingWasSaved();
    }
}
