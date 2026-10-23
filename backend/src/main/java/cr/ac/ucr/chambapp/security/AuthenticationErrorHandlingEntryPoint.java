package cr.ac.ucr.chambapp.security;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import cr.ac.ucr.chambapp.api.responses.ErrorResponse;
import cr.ac.ucr.chambapp.exception.ErrorCode;
import cr.ac.ucr.chambapp.session.SessionContextHolder;

import java.io.IOException;
import java.io.OutputStream;

@Component
public class AuthenticationErrorHandlingEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public AuthenticationErrorHandlingEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        ErrorResponse errorResponse = new ErrorResponse(
                ErrorCode.NO_AUTORIZADO.message(),
                ErrorCode.NO_AUTORIZADO.code(),
                SessionContextHolder.getSession().correlationId());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        OutputStream out = response.getOutputStream();
        objectMapper.writeValue(out, errorResponse);
        out.flush();
    }
}
