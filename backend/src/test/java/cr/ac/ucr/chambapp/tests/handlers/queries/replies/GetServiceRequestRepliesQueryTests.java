package cr.ac.ucr.chambapp.tests.handlers.queries.replies;

import cr.ac.ucr.chambapp.handlers.queries.replies.GetServiceRequestRepliesQuery;
import cr.ac.ucr.chambapp.handlers.queries.replies.GetServiceRequestRepliesQuery.Result;
import cr.ac.ucr.chambapp.handlers.queries.replies.impl.GetServiceRequestRepliesQueryImpl;
import cr.ac.ucr.chambapp.persistence.model.CantonEntity;
import cr.ac.ucr.chambapp.persistence.model.ProvinceEntity;
import cr.ac.ucr.chambapp.persistence.model.ReplyStatus;
import cr.ac.ucr.chambapp.persistence.model.RequestStatus;
import cr.ac.ucr.chambapp.persistence.model.ServiceCategoryEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestEntity;
import cr.ac.ucr.chambapp.persistence.model.ServiceRequestReplyEntity;
import cr.ac.ucr.chambapp.persistence.model.UserAccountEntity;
import cr.ac.ucr.chambapp.persistence.model.UserRole;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestReplyRepository;
import cr.ac.ucr.chambapp.persistence.repositories.ServiceRequestRepository;
import cr.ac.ucr.chambapp.persistence.repositories.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetServiceRequestRepliesQueryTests {

    private static final UUID CLIENT_ID = UUID.randomUUID();
    private static final UUID OTHER_CLIENT_ID = UUID.randomUUID();
    private static final UUID REQUEST_ID = UUID.randomUUID();
    private static final UUID JORGE_ID = UUID.randomUUID();
    private static final UUID LUIS_ID = UUID.randomUUID();
    private static final BigDecimal MIN_FEE = BigDecimal.valueOf(20000);
    private static final BigDecimal MAX_FEE = BigDecimal.valueOf(45000);
    private static final BigDecimal COMMISSION = BigDecimal.valueOf(15);
    private static final BigDecimal JORGE_FEE = BigDecimal.valueOf(30000);
    private static final BigDecimal LUIS_FEE = BigDecimal.valueOf(28000);

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceRequestReplyRepository replyRepository;
    @Mock
    private UserAccountRepository userAccountRepository;
    @InjectMocks
    private GetServiceRequestRepliesQueryImpl query;

    private ServiceRequestEntity givenARequestOfTheClient() {
        var request = new ServiceRequestEntity("SOL-0217", CLIENT_ID,
                new ServiceCategoryEntity("Reparación de urgencia", MIN_FEE, MAX_FEE, COMMISSION),
                new CantonEntity(new ProvinceEntity("Cartago"), "Paraíso"),
                "Frente a la iglesia", "Fuga de agua");
        ReflectionTestUtils.setField(request, "id", REQUEST_ID);
        when(requestRepository.findByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.of(request));
        return request;
    }

    private UserAccountEntity account(UUID id, String email) {
        var account = new UserAccountEntity(email, "hash", UserRole.SERVICE_PROVIDER);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    @Test
    public void returnsOnlyPendingRepliesWithTheSavedFeeRange() {
        // Given
        var request = givenARequestOfTheClient();
        var jorge = new ServiceRequestReplyEntity(request, JORGE_ID, JORGE_FEE);
        var luis = new ServiceRequestReplyEntity(request, LUIS_ID, LUIS_FEE);
        when(replyRepository.findAllByRequestIdAndStatusOrderByCreatedAtAsc(REQUEST_ID, ReplyStatus.PENDING))
                .thenReturn(List.of(jorge, luis));
        when(userAccountRepository.findAllById(List.of(JORGE_ID, LUIS_ID))).thenReturn(List.of(
                account(JORGE_ID, "jorge.brenes@correo.cr"), account(LUIS_ID, "luis.mora@correo.cr")));

        // When
        var result = query.query(CLIENT_ID, REQUEST_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertEquals("PENDING", found.requestStatus());
        assertEquals(MIN_FEE, found.minFee());
        assertEquals(MAX_FEE, found.maxFee());
        assertEquals(List.of("jorge.brenes@correo.cr", "luis.mora@correo.cr"), found.replies().stream()
                .map(GetServiceRequestRepliesQuery.ReplyItem::providerEmail).toList());
        assertEquals(List.of(JORGE_FEE, LUIS_FEE), found.replies().stream()
                .map(GetServiceRequestRepliesQuery.ReplyItem::proposedFee).toList());
    }

    @Test
    public void returnsEmptyListWhenThereAreNoReplies() {
        // Given
        givenARequestOfTheClient();
        when(replyRepository.findAllByRequestIdAndStatusOrderByCreatedAtAsc(REQUEST_ID, ReplyStatus.PENDING))
                .thenReturn(List.of());

        // When
        var result = query.query(CLIENT_ID, REQUEST_ID);

        // Then
        var found = assertInstanceOf(Result.Found.class, result);
        assertTrue(found.replies().isEmpty());
        assertEquals("PENDING", found.requestStatus());
    }

    @Test
    public void anotherClientsRequestIsNotFound() {
        // Given
        when(requestRepository.findByIdAndClientId(REQUEST_ID, OTHER_CLIENT_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(OTHER_CLIENT_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.RequestNotFound(), result);
    }

    @Test
    public void unknownRequestIsNotFound() {
        // Given
        when(requestRepository.findByIdAndClientId(REQUEST_ID, CLIENT_ID)).thenReturn(Optional.empty());

        // When
        var result = query.query(CLIENT_ID, REQUEST_ID);

        // Then
        assertEquals(new Result.RequestNotFound(), result);
    }

    @Test
    public void listingDoesNotChangeAnyStatus() {
        // Given
        var request = givenARequestOfTheClient();
        var jorge = new ServiceRequestReplyEntity(request, JORGE_ID, JORGE_FEE);
        when(replyRepository.findAllByRequestIdAndStatusOrderByCreatedAtAsc(REQUEST_ID, ReplyStatus.PENDING))
                .thenReturn(List.of(jorge));

        // When
        query.query(CLIENT_ID, REQUEST_ID);

        // Then
        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals(ReplyStatus.PENDING, jorge.getStatus());
        verify(requestRepository, never()).save(any());
        verify(replyRepository, never()).save(any());
    }
}
