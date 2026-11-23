package cr.ac.ucr.chambapp.tests.handlers.queries.availablerequests;

import cr.ac.ucr.chambapp.handlers.queries.availablerequests.GetAvailableServiceRequestQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.availablerequests.impl.GetAvailableServiceRequestQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ProviderProfileRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestDismissalRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetAvailableServiceRequestQueryTests {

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
    private GetAvailableServiceRequestQueryImpl query;

    private ServiceRequestEntity givenARequest() {
        var request = new ServiceRequestEntity("SOL-0300", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba"),
                "Barrio San Cayetano", "Fuga de agua en la tubería del baño");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(request));
        lenient().when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any()))
                .thenReturn(true);
        return request;
    }

    private void givenTheProviderReplied(ServiceRequestEntity request) {
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID))
                .thenReturn(Optional.of(new ServiceRequestReplyEntity(request, PROVIDER_ID, PROPOSED_FEE)));
    }

    @Test
    public void pendingUnansweredRequestIsAvailable() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        var available = assertInstanceOf(Result.Available.class, result);
        assertEquals("SOL-0300", available.request().requestNumber());
        assertEquals("Turrialba", available.request().cantonName());
        assertEquals(MIN_FEE, available.request().minFee());
        assertEquals(MAX_FEE, available.request().maxFee());
    }

    @Test
    public void answeredRequestShowsTheReply() {
        // Given
        var request = givenARequest();
        givenTheProviderReplied(request);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        var replied = assertInstanceOf(Result.AlreadyReplied.class, result);
        assertEquals(PROPOSED_FEE, replied.reply().proposedFee());
        assertEquals("PENDING", replied.reply().status());
    }

    @Test
    public void answeredRequestThatIsNoLongerPendingStillShowsTheReply() {
        // Given
        var request = givenARequest();
        request.hire();
        givenTheProviderReplied(request);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertInstanceOf(Result.AlreadyReplied.class, result);
    }

    @Test
    public void notPendingUnansweredRequestIsNotAvailable() {
        // Given
        var request = givenARequest();
        request.cancel();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.NotAvailable(), result);
    }

    @Test
    public void dismissedRequestIsNotAvailable() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(true);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.NotAvailable(), result);
    }

    @Test
    public void requestOutsideTheProviderProfileIsNotAvailable() {
        // Given
        givenARequest();
        when(replyRepository.findByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(Optional.empty());
        when(dismissalRepository.existsByRequestIdAndProviderId(REQUEST_ID, PROVIDER_ID)).thenReturn(false);
        when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any())).thenReturn(false);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.NotAvailable(), result);
    }

    @Test
    public void answeredRequestThatNoLongerMatchesStillShowsTheReply() {
        // Given
        var request = givenARequest();
        givenTheProviderReplied(request);
        lenient().when(profileRepository.providerMatchesRequest(eq(PROVIDER_ID), any(), any())).thenReturn(false);

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertInstanceOf(Result.AlreadyReplied.class, result);
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(PROVIDER_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.RequestNotFound(), result);
    }
}
