package ar.com.tienda.service;

import ar.com.tienda.modelo.PasswordResetToken;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.repository.PasswordResetTokenRepository;
import ar.com.tienda.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int EXPIRACION_MINUTOS = 60;
    private static final SecureRandom RND = new SecureRandom();

    private final PasswordResetTokenRepository tokenRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.url.base:http://localhost:8080}")
    private String baseUrl;

    @Transactional
    public void solicitar(String email) {
        if (email == null || email.isBlank()) return;
        Usuario u = usuarioRepo.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (u == null) {
            // No revelamos si el email existe o no
            return;
        }
        tokenRepo.deleteByUsuarioId(u.getId());

        PasswordResetToken t = new PasswordResetToken();
        t.setToken(generarToken());
        t.setUsuario(u);
        t.setFechaExpiracion(LocalDateTime.now().plusMinutes(EXPIRACION_MINUTOS));
        tokenRepo.save(t);

        String link = baseUrl + "/reset-password?token=" + t.getToken();
        String html = buildHtml(u.getNombre(), link);
        emailService.send(u.getEmail(), "Recuperá tu contraseña — Tutienda", html);
    }

    @Transactional
    public boolean cambiarPassword(String token, String nueva) {
        if (token == null || nueva == null) return false;
        PasswordResetToken t = tokenRepo.findByToken(token).orElse(null);
        if (t == null || t.isUsado() || t.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            return false;
        }
        Usuario u = t.getUsuario();
        u.setPassword(passwordEncoder.encode(nueva));
        usuarioRepo.save(u);

        t.setUsado(true);
        tokenRepo.save(t);
        return true;
    }

    private String generarToken() {
        byte[] bytes = new byte[32];
        RND.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String buildHtml(String nombre, String link) {
        return """
            <div style="font-family:Arial,sans-serif;max-width:520px;margin:0 auto;padding:24px;color:#0F172A">
              <h2 style="color:#4F46E5;margin-top:0">Recuperá tu contraseña</h2>
              <p>Hola <strong>%s</strong>,</p>
              <p>Recibimos un pedido para restablecer la contraseña de tu cuenta en <strong>Tutienda</strong>.</p>
              <p style="margin:28px 0">
                <a href="%s"
                   style="background:#6366F1;color:#fff;padding:12px 22px;border-radius:10px;
                          text-decoration:none;font-weight:700;display:inline-block">
                  Crear nueva contraseña
                </a>
              </p>
              <p style="color:#64748B;font-size:14px">
                El link vence en %d minutos. Si no fuiste vos, ignorá este mail.
              </p>
              <p style="color:#94A3B8;font-size:12px;margin-top:28px">
                Tutienda · La plataforma para crear tu tienda online
              </p>
            </div>
            """.formatted(nombre, link, EXPIRACION_MINUTOS);
    }
}