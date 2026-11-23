package cr.ac.ucr.chambapp.api.controllers;

import cr.ac.ucr.chambapp.api.request.ReplyToRequestRequest;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.api.responses.ProviderReplyResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.handlers.commands.replies.ReplyToRequestHandler;
import cr.ac.ucr.chambapp.session.Session;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/private/service-provider/service-requests")
public class ReplyToRequestController {

    private final ReplyToRequestHandler replyToRequestHandler;

    public ReplyToRequestController(ReplyToRequestHandler replyToRequestHandler) {
        this.replyToRequestHandler = replyToRequestHandler;
    }

    @PostMapping("/{id}/replies")
    public ResponseEntity<?> reply(@PathVariable UUID id, @RequestBody ReplyToRequestRequest request) {
        Session session = SessionContextHolder.getSession();
        UUID correlationId = session.correlationId();
        var command = new ReplyToRequestHandler.Command(session.id(), id, request.proposedFee());
        return switch (replyToRequestHandler.handle(command)) {
            case ReplyToRequestHandler.Result.Replied replied -> ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ProviderReplyResponse(replied.id(), replied.requestId(), replied.proposedFee(),
                            replied.status(), replied.createdAt()));
            case ReplyToRequestHandler.Result.MissingField missing -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUIRED_FIELDS, correlationId, missing.field()));
            case ReplyToRequestHandler.Result.FeeNotWholeAmount ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.FEE_NOT_WHOLE_AMOUNT, correlationId));
            case ReplyToRequestHandler.Result.RequestNotFound ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.SERVICE_REQUEST_NOT_FOUND, correlationId));
            case ReplyToRequestHandler.Result.AlreadyReplied ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REPLY_ALREADY_SENT, correlationId));
            case ReplyToRequestHandler.Result.NotAvailable ignored -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.REQUEST_NOT_AVAILABLE, correlationId));
            case ReplyToRequestHandler.Result.FeeOutOfRange range -> ResponseEntity.badRequest()
                    .body(ErrorResponse.of(ErrorCode.FEE_OUT_OF_RANGE, correlationId,
                            range.minFee().stripTrailingZeros().toPlainString(),
                            range.maxFee().stripTrailingZeros().toPlainString()));
        };
    }
}
