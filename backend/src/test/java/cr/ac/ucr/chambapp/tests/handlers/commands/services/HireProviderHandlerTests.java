package cr.ac.ucr.chambapp.tests.handlers.commands.services;

import cr.ac.ucr.chambapp.handlers.commands.services.HireProviderHandler;
import cr.ac.ucr.chambapp.handlers.commands.services.HireProviderHandler.Result;
import cr.ac.ucr.chambapp.handlers.commands.services.impl.HireProviderHandlerImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ReplyStatus;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceStatus;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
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
public class HireProviderHandlerTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID OTHER_CLIENT_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final UUID CHOSEN_REPLY_ID = UUID.randomUUID();
    private static final UUID CHOSEN_PROVIDER_ID = UUID.randomUUID();
    private static final UUID LUIS_PROVIDER_ID = UUID.randomUUID();
    private static final UUID MARCO_PROVIDER_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal CHOSEN_FEE = BigDecimal.valueOf(30000);
    private static final BigDecimal LUIS_FEE = BigDecimal.valueOf(28000);
    private static final BigDecimal MARCO_FEE = BigDecimal.valueOf(22000);
    private static final String PROVIDER_EMAIL = "jorge.brenes@correo.cr";

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceRequestReplyRepository replyRepository;
    @Mock
    private ServiceRepository serviceRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private HireProviderHandlerImpl handler;

    private ServiceRequestEntity givenARequestOfTheClient() {
        var request = new ServiceRequestEntity("SOL-0217", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"),
                "Frente a la iglesia", "Fuga de agua en la tubería del baño");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        when(requestRepository.findWithLockByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.of(request));
        return request;
    }

    private ServiceRequestReplyEntity aReply(ServiceRequestEntity request, UUID providerId, BigDecimal fee) {
        return new ServiceRequestReplyEntity(request, providerId, fee);
    }

    private ServiceRequestReplyEntity givenTheChosenReply(ServiceRequestEntity request) {
        var reply = aReply(request, CHOSEN_PROVIDER_ID, CHOSEN_FEE);
        ReflectionTestUtils.setField(reply, "id", CHOSEN_REPLY_ID);
        when(replyRepository.findByIdAndRequestId(CHOSEN_REPLY_ID, REQUEST_ID)).thenReturn(Optional.of(reply));
        return reply;
    }

    private Result whenHiring() {
        return handler.handle(new HireProviderHandler.Command(CLIENT_ID, REQUEST_ID, CHOSEN_REPLY_ID));
    }

    private void thenNothingWasSaved() {
        verify(serviceRepository, never()).save(any());
        verify(requestRepository, never()).save(any());
    }

    private void givenTheServiceIsSavedAndTheProviderExists() {
        when(serviceRepository.save(any(ServiceEntity.class))).then(returnsFirstArg());
        when(userAccountRepository.findById(CHOSEN_PROVIDER_ID)).thenReturn(Optional.of(
                new UserAccountEntity(PROVIDER_EMAIL, "hash", UserRole.SERVICE_PROVIDER)));
    }

    @Test
    public void hireCreatesConfirmedServiceWithTheProposedFee() {
        // Given
        var request = givenARequestOfTheClient();
        var chosen = givenTheChosenReply(request);
        when(replyRepository.findAllByRequestId(REQUEST_ID)).thenReturn(List.of(chosen));
        givenTheServiceIsSavedAndTheProviderExists();

        // When
        var result = whenHiring();

        // Then
        var hired = assertInstanceOf(Result.Hired.class, result);
        assertEquals("CONFIRMED", hired.status());
        assertEquals(CHOSEN_FEE, hired.finalFee());
        assertEquals(PROVIDER_EMAIL, hired.providerEmail());
        assertEquals("SOL-0217", hired.requestNumber());
        assertEquals("Paraíso", hired.cantonName());
        assertEquals("Cartago", hired.provinceName());
        var captor = ArgumentCaptor.forClass(ServiceEntity.class);
        verify(serviceRepository).save(captor.capture());
        var service = captor.getValue();
        assertEquals(CLIENT_ID, service.getClientId());
        assertEquals(CHOSEN_PROVIDER_ID, service.getProviderId());
        assertEquals(CHOSEN_FEE, service.getFinalFee());
        assertEquals(ServiceStatus.CONFIRMED, service.getStatus());
        assertEquals(request, service.getRequest());
    }

    @Test
    public void hireAcceptsTheChosenReplyAndDiscardsTheOthers() {
        // Given
        var request = givenARequestOfTheClient();
        var chosen = givenTheChosenReply(request);
        var luis = aReply(request, LUIS_PROVIDER_ID, LUIS_FEE);
        var marco = aReply(request, MARCO_PROVIDER_ID, MARCO_FEE);
        when(replyRepository.findAllByRequestId(REQUEST_ID)).thenReturn(List.of(luis, chosen, marco));
        givenTheServiceIsSavedAndTheProviderExists();

        // When
        whenHiring();

        // Then
        assertEquals(ReplyStatus.ACCEPTED, chosen.getStatus());
        assertEquals(ReplyStatus.DISCARDED, luis.getStatus());
        assertEquals(ReplyStatus.DISCARDED, marco.getStatus());
    }

    @Test
    public void hireMovesTheRequestToHired() {
        // Given
        var request = givenARequestOfTheClient();
        var chosen = givenTheChosenReply(request);
        when(replyRepository.findAllByRequestId(REQUEST_ID)).thenReturn(List.of(chosen));
        givenTheServiceIsSavedAndTheProviderExists();

        // When
        whenHiring();

        // Then
        assertEquals(RequestStatus.HIRED, request.getStatus());
        verify(requestRepository).save(request);
    }

    @Test
    public void onlyPendingRepliesAreDiscarded() {
        // Given
        var request = givenARequestOfTheClient();
        var chosen = givenTheChosenReply(request);
        var alreadyDiscarded = aReply(request, LUIS_PROVIDER_ID, LUIS_FEE);
        alreadyDiscarded.discard();
        var pending = aReply(request, MARCO_PROVIDER_ID, MARCO_FEE);
        when(replyRepository.findAllByRequestId(REQUEST_ID)).thenReturn(List.of(chosen, alreadyDiscarded, pending));
        givenTheServiceIsSavedAndTheProviderExists();

        // When
        whenHiring();

        // Then
        assertEquals(ReplyStatus.ACCEPTED, chosen.getStatus());
        assertEquals(ReplyStatus.DISCARDED, alreadyDiscarded.getStatus());
        assertEquals(ReplyStatus.DISCARDED, pending.getStatus());
    }

    @Test
    public void missingReplyIdIsRejectedNamingTheField() {
        // Given
        var command = new HireProviderHandler.Command(CLIENT_ID, REQUEST_ID, null);

        // When
        var result = handler.handle(command);

        // Then
        assertEquals(new Result.MissingField("replyId"), result);
        verifyNoInteractions(requestRepository, replyRepository, serviceRepository, userAccountRepository);
    }

    @Test
    public void anotherClientsRequestIsNotFound() {
        // Given
        when(requestRepository.findWithLockByIdAndClientId(REQUEST_ID, OTHER_CLIENT_ID))
                .thenReturn(Optional.empty());

        // When
        var result = handler.handle(new HireProviderHandler.Command(OTHER_CLIENT_ID, REQUEST_ID,
                CHOSEN_REPLY_ID));

        // Then
        assertEquals(new Result.RequestNotFound(), result);
        thenNothingWasSaved();
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(requestRepository.findWithLockByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.empty());

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.RequestNotFound(), result);
        thenNothingWasSaved();
    }

    @Test
    public void alreadyHiredRequestIsRejectedAndKeepsTheFirstProvider() {
        // Given
        var request = givenARequestOfTheClient();
        request.hire();

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.AlreadyHired(), result);
        assertEquals(RequestStatus.HIRED, request.getStatus());
        thenNothingWasSaved();
        verifyNoInteractions(replyRepository);
    }

    @Test
    public void cancelledRequestIsNotHireable() {
        // Given
        var request = givenARequestOfTheClient();
        request.cancel();

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.NotHireable(), result);
        assertEquals(RequestStatus.CANCELLED, request.getStatus());
        thenNothingWasSaved();
        verifyNoInteractions(replyRepository);
    }

    @Test
    public void replyOfAnotherRequestIsNotAvailable() {
        // Given
        givenARequestOfTheClient();
        when(replyRepository.findByIdAndRequestId(CHOSEN_REPLY_ID, REQUEST_ID)).thenReturn(Optional.empty());

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.ReplyNotAvailable(), result);
        thenNothingWasSaved();
    }

    @Test
    public void discardedReplyIsNotAvailable() {
        // Given
        var request = givenARequestOfTheClient();
        var reply = givenTheChosenReply(request);
        reply.discard();

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.ReplyNotAvailable(), result);
        assertEquals(ReplyStatus.DISCARDED, reply.getStatus());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        thenNothingWasSaved();
    }

    @Test
    public void acceptedReplyIsNotAvailable() {
        // Given
        var request = givenARequestOfTheClient();
        var reply = givenTheChosenReply(request);
        reply.accept();

        // When
        var result = whenHiring();

        // Then
        assertEquals(new Result.ReplyNotAvailable(), result);
        assertEquals(ReplyStatus.ACCEPTED, reply.getStatus());
        assertEquals(RequestStatus.PENDING, request.getStatus());
        thenNothingWasSaved();
    }
}
