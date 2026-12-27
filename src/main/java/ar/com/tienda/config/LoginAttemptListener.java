package ar.com.tienda.config;

import ar.com.tienda.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginAttemptListener {

    private final RateLimitService rateLimitService;

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        rateLimitService.recordLoginFailure(event.getAuthentication().getName());
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        rateLimitService.clearLogin(event.getAuthentication().getName());
    }
}