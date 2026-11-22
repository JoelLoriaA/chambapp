package cr.ac.ucr.chambapp.tests.handlers.commands.services;

import cr.ac.ucr.chambapp.handlers.commands.services.UpdateServiceStatusHandler;
import cr.ac.ucr.chambapp.handlers.commands.services.UpdateServiceStatusHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.services.events.ServiceCompletedEvent;
import cr.ac.ucr.chambapp.handlers.commands.services.impl.UpdateServiceStatusHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatusHistoryEntity;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UpdateServiceStatusHandlerTests {

    private static final UUID SERVICE_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID PROVIDER_ID = UUID.randomUUID();
    private static final UUID OTHER_PROVIDER_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal FINAL_FEE = BigDecimal.valueOf(30000);

    @Mock
    private ServiceRepository serviceRepository;
    @Mock
    private ServiceStatusHistoryRepository historyRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @InjectMocks
    private UpdateServiceStatusHandlerImpl handler;

    private ServiceEntity givenAServiceIn(ServiceStatus status) {
        var request = new ServiceRequestEntity("SOL-0217", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"),
                "Frente a la iglesia", "Fuga de agua en la tubería del baño");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        var service = new ServiceEntity(request, CLIENT_ID, PROVIDER_ID, FINAL_FEE);
        ReflectionTestUtils.setField(service, "id", SERVICE_ID);
        service.advanceTo(status);
        when(serviceRepository.findWithLockById(SERVICE_ID)).thenReturn(Optional.of(service));
        return service;
    }

    private void givenTheServiceIsSaved() {
        when(serviceRepository.saveAndFlush(any(ServiceEntity.class))).then(returnsFirstArg());
    }

    private Result whenJorgeRegisters(String target) {
        return handler.handle(new UpdateServiceStatusHandler.Command(PROVIDER_ID, SERVICE_ID, target));
    }

    private ServiceStatusHistoryEntity thenOneHistoryRowWasSaved() {
        var captor = ArgumentCaptor.forClass(ServiceStatusHistoryEntity.class);
        verify(historyRepository).save(captor.capture());
        return captor.getValue();
    }

    private void thenNothingChanged() {
        verify(serviceRepository, never()).saveAndFlush(any());
        verifyNoInteractions(historyRepository, eventPublisher);
    }

    @Test
    public void confirmedToOnTheWayUpdatesTheStatusAndWritesHistory() {
        // Given
        var service = givenAServiceIn(ServiceStatus.CONFIRMED);
        givenTheServiceIsSaved();

        // When
        var result = whenJorgeRegisters("ON_THE_WAY");

        // Then
        var updated = assertInstanceOf(Result.Updated.class, result);
        assertEquals("CONFIRMED", updated.previousStatus());
        assertEquals("ON_THE_WAY", updated.currentStatus());
        assertEquals("SOL-0217", updated.requestNumber());
        assertEquals(ServiceStatus.ON_THE_WAY, service.getStatus());
        var history = thenOneHistoryRowWasSaved();
        assertEquals(service, history.getService());
        assertEquals(ServiceStatus.CONFIRMED, history.getFromStatus());
        assertEquals(ServiceStatus.ON_THE_WAY, history.getToStatus());
        assertEquals(PROVIDER_ID, history.getChangedBy());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    public void onTheWayToInProgressUpdatesTheStatusAndWritesHistory() {
        // Given
        var service = givenAServiceIn(ServiceStatus.ON_THE_WAY);
        givenTheServiceIsSaved();

        // When
        var result = whenJorgeRegisters("IN_PROGRESS");

        // Then
        var updated = assertInstanceOf(Result.Updated.class, result);
        assertEquals("ON_THE_WAY", updated.previousStatus());
        assertEquals("IN_PROGRESS", updated.currentStatus());
        assertEquals(ServiceStatus.IN_PROGRESS, service.getStatus());
        var history = thenOneHistoryRowWasSaved();
        assertEquals(ServiceStatus.ON_THE_WAY, history.getFromStatus());
        assertEquals(ServiceStatus.IN_PROGRESS, history.getToStatus());
        assertEquals(PROVIDER_ID, history.getChangedBy());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    public void inProgressToCompletedPublishesTheCompletionEvent() {
        // Given
        var service = givenAServiceIn(ServiceStatus.IN_PROGRESS);
        givenTheServiceIsSaved();

        // When
        var result = whenJorgeRegisters("COMPLETED");

        // Then
        var updated = assertInstanceOf(Result.Updated.class, result);
        assertEquals("COMPLETED", updated.currentStatus());
        assertEquals(ServiceStatus.COMPLETED, service.getStatus());
        var history = thenOneHistoryRowWasSaved();
        assertEquals(ServiceStatus.IN_PROGRESS, history.getFromStatus());
        assertEquals(ServiceStatus.COMPLETED, history.getToStatus());
        verify(eventPublisher).publishEvent(
                new ServiceCompletedEvent(SERVICE_ID, REQUEST_ID, CLIENT_ID, PROVIDER_ID, FINAL_FEE));
    }

    @Test
    public void completedFromConfirmedIsRejectedNamingOnTheWay() {
        // Given
        var service = givenAServiceIn(ServiceStatus.CONFIRMED);

        // When
        var result = whenJorgeRegisters("COMPLETED");

        // Then
        assertEquals(new Result.InvalidStatusTransition("CONFIRMED", "ON_THE_WAY"), result);
        assertEquals(ServiceStatus.CONFIRMED, service.getStatus());
        thenNothingChanged();
    }

    @Test
    public void completedFromOnTheWayIsRejectedNamingInProgress() {
        // Given
        var service = givenAServiceIn(ServiceStatus.ON_THE_WAY);

        // When
        var result = whenJorgeRegisters("COMPLETED");

        // Then
        assertEquals(new Result.InvalidStatusTransition("ON_THE_WAY", "IN_PROGRESS"), result);
        assertEquals(ServiceStatus.ON_THE_WAY, service.getStatus());
        thenNothingChanged();
    }

    @Test
    public void goingBackIsRejected() {
        // Given
        var service = givenAServiceIn(ServiceStatus.ON_THE_WAY);

        // When
        var result = whenJorgeRegisters("CONFIRMED");

        // Then
        assertEquals(new Result.InvalidStatusTransition("ON_THE_WAY", "IN_PROGRESS"), result);
        assertEquals(ServiceStatus.ON_THE_WAY, service.getStatus());
        thenNothingChanged();
    }

    @Test
    public void unknownStatusIsRejectedNamingTheNextAllowed() {
        // Given
        givenAServiceIn(ServiceStatus.CONFIRMED);

        // When
        var result = whenJorgeRegisters("FINISHED");

        // Then
        assertEquals(new Result.InvalidStatusTransition("CONFIRMED", "ON_THE_WAY"), result);
        thenNothingChanged();
    }

    @Test
    public void completedServiceIsRejected() {
        // Given
        givenAServiceIn(ServiceStatus.COMPLETED);

        // When
        var result = whenJorgeRegisters("COMPLETED");

        // Then
        assertEquals(new Result.ServiceAlreadyCompleted(), result);
        thenNothingChanged();
    }

    @Test
    public void cancelledServiceIsRejected() {
        // Given
        givenAServiceIn(ServiceStatus.CANCELLED);

        // When
        var result = whenJorgeRegisters("ON_THE_WAY");

        // Then
        assertEquals(new Result.ServiceCancelled(), result);
        thenNothingChanged();
    }

    @Test
    public void serviceOfAnotherProviderIsNotFound() {
        // Given
        var service = givenAServiceIn(ServiceStatus.CONFIRMED);

        // When
        var result = handler.handle(new UpdateServiceStatusHandler.Command(OTHER_PROVIDER_ID, SERVICE_ID,
                "ON_THE_WAY"));

        // Then
        assertEquals(new Result.ServiceNotFound(), result);
        assertEquals(ServiceStatus.CONFIRMED, service.getStatus());
        thenNothingChanged();
    }

    @Test
    public void unknownServiceIsNotFound() {
        // Given
        when(serviceRepository.findWithLockById(SERVICE_ID)).thenReturn(Optional.empty());

        // When
        var result = whenJorgeRegisters("ON_THE_WAY");

        // Then
        assertEquals(new Result.ServiceNotFound(), result);
        thenNothingChanged();
    }

    @Test
    public void missingTargetStatusIsRejectedNamingTheField() {
        // When
        var result = whenJorgeRegisters(null);

        // Then
        assertEquals(new Result.MissingField("targetStatus"), result);
        verifyNoInteractions(serviceRepository, historyRepository, eventPublisher);
    }
}
