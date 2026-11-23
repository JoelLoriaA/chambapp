package cr.ac.ucr.chambapp.tests.handlers.commands.dismissals;

import cr.ac.ucr.chambapp.handlers.commands.dismissals.DismissRequestHandler;
import cr.ac.ucr.chambapp.handlers.commands.dismissals.DismissRequestHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.dismissals.impl.DismissRequestHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestDismissalEntity;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DismissRequestHandlerTests {

    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal PROPOSED_FEE = BigDecimal.valueOf(30000);

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceRequestReplyRepository replyRepository;
    @Mock
    private ServiceRequestDismissalRepository dismissalRepository;
    @Mock
    private ProviderProfileRepository profileRepository;
    @InjectMocks
    private DismissRequestHandlerImpl handler;

    private ServiceRequestEntity givenARequest() {
        var request = new ServiceRequestEntity("SOL-0300", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba"),
                "Barrio San Cayetano", "Fuga de agua en la tubería del baño");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        when(requestRepository.findWithLockById(REQUEST_ID)).thenReturn(Optional.of(request));
        lenient().when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any()))
                .thenReturn(true);
        return request;
    }

    private Result whenDismissing() {
        return handler.handle(new DismissRequestHandler.Command(PROVIDER_ID, REQUEST_ID));
    }

    @Test
    public void dismissSavesOneDismissalAndNoReply() {
        // Given
        var request = givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.Dismissed(), result);
        var captor = ArgumentCaptor.forClass(ServiceRequestDismissalEntity.class);
        verify(dismissalRepository).save(captor.capture());
        assertEquals(PROVIDER_ID, captor.getValue().getProviderId());
        assertEquals(request, captor.getValue().getRequest());
        verify(replyRepository, never()).save(any());
    }

    @Test
    public void dismissingTwiceKeepsOneDismissal() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(true);

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.Dismissed(), result);
        verify(dismissalRepository, never()).save(any());
    }

    @Test
    public void answeredRequestCannotBeDismissed() {
        // Given
        var request = givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID))
                .thenReturn(Optional.of(new ServiceRequestReplyEntity(request, PROVIDER_ID, PROPOSED_FEE)));

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.AlreadyReplied(), result);
        verify(dismissalRepository, never()).save(any());
    }

    @Test
    public void notPendingRequestCannotBeDismissed() {
        // Given
        var request = givenARequest();
        request.cancel();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.NotAvailable(), result);
        verify(dismissalRepository, never()).save(any());
    }

    @Test
    public void providerThatDoesNotMatchCannotDismissAndSavesNothing() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any())).thenReturn(false);

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.NotAvailable(), result);
        verify(dismissalRepository, never()).save(any());
    }

    @Test
    public void statusIsCheckedAfterTheLock() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);

        // When
        whenDismissing();

        // Then
        verify(requestRepository).findWithLockById(REQUEST_ID);
        verify(requestRepository, never()).findById(any());
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(requestRepository.findWithLockById(REQUEST_ID)).thenReturn(Optional.empty());

        // When
        var result = whenDismissing();

        // Then
        assertEquals(new Result.RequestNotFound(), result);
        verify(dismissalRepository, never()).save(any());
    }

    @Test
    public void dismissalDoesNotChangeTheRequestStatus() {
        // Given
        var request = givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);

        // When
        whenDismissing();

        // Then
        assertEquals(RequestStatus.PENDING, request.getStatus());
        verify(requestRepository, never()).save(any());
    }
}
