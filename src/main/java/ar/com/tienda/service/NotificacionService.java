package ar.com.tienda.service;
import ar.com.tienda.modelo.Pedido;
import ar.com.tienda.modelo.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    public void bienvenida(Usuario u) {
        log.info("""
            ┌──────────────────────────────────────────────────────────────
            │ 📧 EMAIL SIMULADO → {}
            │ Asunto: ¡Bienvenido/a a StyleHub!
            │ Hola {}, tu cuenta fue creada correctamente.
            │ Ya podés explorar el catálogo y realizar pedidos.
            └──────────────────────────────────────────────────────────────
            """, u.getEmail(), u.getNombre());
    }

    public void pedidoConfirmado(Pedido p) {
        String detalle = p.getDetalles().stream()
                .map(d -> "│   • " + d.getProducto().getNombre()
                        + " — " + d.getTalle() + "/" + d.getColor()
                        + " × " + d.getCantidad()
                        + "  ($" + d.getSubtotal() + ")")
                .collect(Collectors.joining("\n"));
        log.info("""
            ┌──────────────────────────────────────────────────────────────
            │ 📧 EMAIL SIMULADO → {}
            │ Asunto: Pedido #{} confirmado
            │ Hola {}, recibimos tu pago. Detalle:
            {}
            │ Total: ${}
            │ Envío a: {}
            └──────────────────────────────────────────────────────────────
            """, p.getUsuario().getEmail(), p.getId(),
                p.getUsuario().getNombre(), detalle, p.getTotal(), p.getDireccionEnvio());
    }

    public void pedidoEnviado(Pedido p) {
        log.info("""
            ┌──────────────────────────────────────────────────────────────
            │ 📧 EMAIL SIMULADO → {}
            │ Asunto: Tu pedido #{} está en camino
            │ Hola {}, despachamos tu pedido a: {}
            └──────────────────────────────────────────────────────────────
            """, p.getUsuario().getEmail(), p.getId(),
                p.getUsuario().getNombre(), p.getDireccionEnvio());
    }

    public void pedidoCancelado(Pedido p) {
        log.info("""
            ┌──────────────────────────────────────────────────────────────
            │ 📧 EMAIL SIMULADO → {}
            │ Asunto: Pedido #{} cancelado
            │ Hola {}, tu pedido fue cancelado.
            │ El stock fue repuesto automáticamente.
            └──────────────────────────────────────────────────────────────
            """, p.getUsuario().getEmail(), p.getId(), p.getUsuario().getNombre());
    }
}