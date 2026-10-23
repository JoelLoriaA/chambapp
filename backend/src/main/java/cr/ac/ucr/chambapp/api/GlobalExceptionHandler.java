package cr.ac.ucr.chambapp.api;

import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.exception.BusinessException;
import cr.ac.ucr.chambapp.session.SessionContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static cr.ac.ucr.chambapp.exception.ErrorCode.ERROR_DESCONOCIDO;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        ErrorResponse response = new ErrorResponse(
                ex.getMessage(),
                ex.getErrorCode().code(),
                SessionContextHolder.getSession().correlationId(),
                ex.getParams().stream().map(String::valueOf).toArray(String[]::new)
        );
        LOGGER.error("Ocurrió una BusinessException", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleException(Throwable ex) {
        ErrorResponse response = new ErrorResponse(
                ex.getMessage(),
                ERROR_DESCONOCIDO.code(),
                SessionContextHolder.getSession().correlationId()
        );
        LOGGER.error("Ocurrió un error no controlado", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
