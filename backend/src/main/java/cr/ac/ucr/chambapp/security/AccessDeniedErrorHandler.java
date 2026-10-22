package cr.ac.ucr.chambapp.security;

import cr.ac.ucr.chambapp.session.SessionContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AccessDeniedErrorHandler implements AccessDeniedHandler {

    private final AuthenticationErrorHandlingEntryPoint authenticationEntryPoint;

    public AccessDeniedErrorHandler(AuthenticationErrorHandlingEntryPoint authenticationEntryPoint) {
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        if (!SessionContextHolder.getSession().isAuthenticated()) {
            authenticationEntryPoint.commence(request, response,
                    new InsufficientAuthenticationException(accessDeniedException.getMessage()));
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
    }
}
