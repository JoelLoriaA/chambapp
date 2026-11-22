package cr.ac.ucr.chambapp.tests.handlers.commands.requests;

import cr.ac.ucr.chambapp.handlers.commands.requests.CancelServiceRequestHandler;
import cr.ac.ucr.chambapp.handlers.commands.requests.CancelServiceRequestHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.requests.impl.CancelServiceRequestHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CancelServiceRequestHandlerTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID OTHER_CLIENT_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(25000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(50000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(12);

    @Mock
    private ServiceRequestRepository repository;
    @InjectMocks
    private CancelServiceRequestHandlerImpl handler;

    private ServiceRequestEntity givenARequestOfTheClient() {
        var request = new ServiceRequestEntity("SOL-0245", CLIENT_ID,
                new ServiceCategoryEntity("Flete", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Turrialba"),
                "Turrialba centro", "Traslado de un sofá");
        when(repository.findByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.of(request));
        return request;
    }

    private Result whenCancelling(UUID clientId) {
        return handler.handle(new CancelServiceRequestHandler.Command(clientId, REQUEST_ID));
    }

    @Test
    public void pendingRequestIsCancelled() {
        // Given
        var request = givenARequestOfTheClient();
        when(repository.save(request)).thenReturn(request);

        // When
        var result = whenCancelling(CLIENT_ID);

        // Then
        var cancelled = assertInstanceOf(Result.Cancelled.class, result);
        assertEquals("CANCELLED", cancelled.status());
        assertEquals("SOL-0245", cancelled.requestNumber());
        assertEquals(RequestStatus.CANCELLED, request.getStatus());
        verify(repository).save(request);
    }

    @Test
    public void alreadyCancelledRequestIsNotCancellable() {
        // Given
        var request = givenARequestOfTheClient();
        request.cancel();

        // When
        var result = whenCancelling(CLIENT_ID);

        // Then
        assertEquals(new Result.NotCancellable(), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void anotherClientsRequestIsNotFound() {
        // Given
        when(repository.findByIdAndClientId(REQUEST_ID, OTHER_CLIENT_ID)).thenReturn(Optional.empty());

        // When
        var result = whenCancelling(OTHER_CLIENT_ID);

        // Then
        assertEquals(new Result.NotFound(), result);
        verify(repository, never()).save(any());
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(repository.findByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.empty());

        // When
        var result = whenCancelling(CLIENT_ID);

        // Then
        assertEquals(new Result.NotFound(), result);
        verify(repository, never()).save(any());
    }
}
