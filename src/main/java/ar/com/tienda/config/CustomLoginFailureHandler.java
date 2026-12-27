package ar.com.tienda.config;

import ar.com.tienda.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomLoginFailureHandler implements AuthenticationFailureHandler {

    private final RateLimitService rateLimitService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String username = request.getParameter("username");
        String msg = "Email o contraseña incorrectos.";

        if (username != null && rateLimitService.isLoginBlocked(username)) {
            long min = Math.max(1, rateLimitService.minutesLeftForLogin(username));
            msg = "Demasiados intentos. Probá en " + min + " minuto(s).";
        }

        request.getSession(true).setAttribute("LOGIN_ERROR_MSG", msg);
        response.sendRedirect(request.getContextPath() + "/login");
    }
}