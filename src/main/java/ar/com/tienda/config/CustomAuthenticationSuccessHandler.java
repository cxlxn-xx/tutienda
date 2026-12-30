package ar.com.tienda.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        // 1) Si vino con ?next=/t/estilo-cool (o similar), volver ahí
        String next = request.getParameter("next");
        if (next != null && next.startsWith("/") && !next.startsWith("//")) {
            response.sendRedirect(request.getContextPath() + next);
            return;
        }

        // 2) Si Spring Security guardó una URL (porque intentaste entrar a una ruta protegida)
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        SavedRequest saved = cache.getRequest(request, response);
        if (saved != null) {
            response.sendRedirect(saved.getRedirectUrl());
            return;
        }

        // 3) Fallback: inicio de la plataforma
        response.sendRedirect(request.getContextPath() + "/");
    }
}