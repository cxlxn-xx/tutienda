package ar.com.tienda.service;

import ar.com.tienda.modelo.Pedido;
import ar.com.tienda.modelo.Usuario;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final EmailService emailService;

    // ======================= BIENVENIDA =======================

    public void bienvenida(Usuario u) {
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:520px;margin:0 auto;color:#0F172A">
              <h2 style="color:#6366F1;margin-top:0">¡Bienvenido/a a Tutienda!</h2>
              <p>Hola <strong>%s</strong>,</p>
              <p>Tu cuenta fue creada correctamente. Ya podés explorar las tiendas y realizar pedidos.</p>
              <p style="color:#64748B;font-size:13px;margin-top:28px">
                Tutienda · La plataforma para crear tu tienda online
              </p>
            </div>
            """.formatted(safe(u.getNombre()));
        emailService.send(u.getEmail(), "¡Bienvenido/a a Tutienda!", html);
        log.info("Bienvenida enviada a {}", u.getEmail());
    }

    // ======================= PEDIDO NUEVO (al vendedor) =======================

    public void nuevoPedido(Pedido p) {
        if (p.getTienda() == null || p.getTienda().getDueno() == null) return;
        String vendedorEmail = p.getTienda().getDueno().getEmail();
        if (vendedorEmail == null || vendedorEmail.isBlank()) return;

        String detalle = p.getDetalles().stream()
                .map(d -> "• " + d.getProducto().getNombre()
                        + " — " + d.getTalle() + "/" + d.getColor()
                        + " × " + d.getCantidad()
                        + "  ($" + d.getSubtotal() + ")")
                .collect(Collectors.joining("<br>"));

        String html = """
            <div style="font-family:Arial,sans-serif;max-width:560px;margin:0 auto;color:#0F172A">
              <h2 style="color:#6366F1;margin-top:0">Tenés un pedido nuevo 🛒</h2>
              <p>Hola <strong>%s</strong>,</p>
              <p>Entró un pedido nuevo en <strong>%s</strong>:</p>
              <p><strong>Pedido #%d</strong> — Total: $%s</p>
              <p style="line-height:1.6">%s</p>
              <p><strong>Cliente:</strong> %s (%s)<br>
                 <strong>Envío:</strong> %s</p>
              <p style="margin-top:24px">
                <a href="%s/panel/pedidos/%d"
                   style="background:#6366F1;color:#fff;padding:12px 22px;border-radius:10px;
                          text-decoration:none;font-weight:700;display:inline-block">
                  Ver pedido en mi panel
                </a>
              </p>
              <p style="color:#64748B;font-size:13px;margin-top:28px">Tutienda</p>
            </div>
            """.formatted(
                safe(p.getTienda().getDueno().getNombre()),
                safe(p.getTienda().getNombre()),
                p.getId(),
                p.getTotal(),
                detalle,
                safe(p.getUsuario().getNombre()),
                safe(p.getUsuario().getEmail()),
                safe(p.getDireccionEnvio()),
                emailBaseUrl(),
                p.getId()
        );

        emailService.send(vendedorEmail,
                "Nuevo pedido #" + p.getId() + " en " + p.getTienda().getNombre(), html);
        log.info("Aviso de pedido nuevo #{} enviado al vendedor {}", p.getId(), vendedorEmail);
    }

    // ======================= PEDIDO CONFIRMADO (al cliente) =======================

    public void pedidoConfirmado(Pedido p) {
        String detalle = p.getDetalles().stream()
                .map(d -> "• " + d.getProducto().getNombre()
                        + " — " + d.getTalle() + "/" + d.getColor()
                        + " × " + d.getCantidad()
                        + "  ($" + d.getSubtotal() + ")")
                .collect(Collectors.joining("<br>"));

        String html = """
            <div style="font-family:Arial,sans-serif;max-width:560px;margin:0 auto;color:#0F172A">
              <h2 style="color:#16A34A;margin-top:0">Pedido #%d confirmado ✅</h2>
              <p>Hola <strong>%s</strong>, recibimos tu pago. Detalle:</p>
              <p style="line-height:1.6">%s</p>
              <p><strong>Total:</strong> $%s<br>
                 <strong>Envío a:</strong> %s</p>
              <p style="color:#64748B;font-size:13px;margin-top:28px">Tutienda</p>
            </div>
            """.formatted(
                p.getId(),
                safe(p.getUsuario().getNombre()),
                detalle,
                p.getTotal(),
                safe(p.getDireccionEnvio())
        );
        emailService.send(p.getUsuario().getEmail(),
                "Pedido #" + p.getId() + " confirmado", html);
        log.info("Confirmación de pedido #{} enviada a {}", p.getId(), p.getUsuario().getEmail());
    }

    // ======================= PEDIDO ENVIADO (al cliente) =======================

    public void pedidoEnviado(Pedido p) {
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:560px;margin:0 auto;color:#0F172A">
              <h2 style="color:#2563EB;margin-top:0">Tu pedido #%d está en camino 🚚</h2>
              <p>Hola <strong>%s</strong>,</p>
              <p>Despachamos tu pedido a: <strong>%s</strong></p>
              <p style="color:#64748B;font-size:13px;margin-top:28px">Tutienda</p>
            </div>
            """.formatted(
                p.getId(),
                safe(p.getUsuario().getNombre()),
                safe(p.getDireccionEnvio())
        );
        emailService.send(p.getUsuario().getEmail(),
                "Pedido #" + p.getId() + " en camino", html);
        log.info("Aviso de envío #{} enviado a {}", p.getId(), p.getUsuario().getEmail());
    }

    // ======================= PEDIDO CANCELADO (al cliente) =======================

    public void pedidoCancelado(Pedido p) {
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:560px;margin:0 auto;color:#0F172A">
              <h2 style="color:#DC2626;margin-top:0">Pedido #%d cancelado</h2>
              <p>Hola <strong>%s</strong>,</p>
              <p>Tu pedido fue cancelado. El stock fue repuesto automáticamente.</p>
              <p style="color:#64748B;font-size:13px;margin-top:28px">Tutienda</p>
            </div>
            """.formatted(
                p.getId(),
                safe(p.getUsuario().getNombre())
        );
        emailService.send(p.getUsuario().getEmail(),
                "Pedido #" + p.getId() + " cancelado", html);
        log.info("Aviso de cancelación #{} enviado a {}", p.getId(), p.getUsuario().getEmail());
    }

    // ======================= Helpers =======================

    private String safe(String s) { return s == null ? "" : s; }

    private String emailBaseUrl() {
        // Lee la URL base que ya usás en PasswordResetService / application.properties
        return System.getenv().getOrDefault("APP_URL_BASE", "http://localhost:8080");
    }
}