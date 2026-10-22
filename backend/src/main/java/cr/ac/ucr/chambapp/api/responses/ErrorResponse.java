package cr.ac.ucr.chambapp.api.responses;

import cr.ac.ucr.chambapp.exception.ErrorCode;

import java.util.UUID;

public record ErrorResponse(
        String message,
        Integer code,
        UUID correlationId,
        String... params
) {

    public static ErrorResponse of(ErrorCode errorCode, UUID correlationId, String... params) {
        return new ErrorResponse(errorCode.message(), errorCode.code(), correlationId, params);
    }
}
