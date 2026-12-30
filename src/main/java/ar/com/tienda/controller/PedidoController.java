package ar.com.tienda.controller;

import ar.com.tienda.datos.DatosEnvio;
import ar.com.tienda.modelo.*;
import ar.com.tienda.service.CarritoService;
import ar.com.tienda.service.PedidoService;
import ar.com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PedidoController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;

    @Value("${app.whatsapp.numero:5491112345678}")
    private String whatsappNumero;

    @Value("${app.transferencia.alias:stylehub.mp}")
    private String transferenciaAlias;

    @Value("${app.transferencia.cbu:0000003100012345678901}")
    private String transferenciaCbu;

    @Value("${app.transferencia.titular:StyleHub S.R.L.}")
    private String transferenciaTitular;

    @PostMapping("/checkout")
    public String iniciarCheckout(@RequestParam String nombreCompleto,
                                  @RequestParam String telefono,
                                  @RequestParam String emailContacto,
                                  @RequestParam String provincia,
                                  @RequestParam String ciudad,
                                  @RequestParam String codigoPostal,
                                  @RequestParam String direccionEnvio,
                                  @RequestParam(required = false) String notasEnvio,
                                  Authentication auth,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        Usuario usuario = usuarioService.porEmail(auth.getName()).orElseThrow();
        Carrito carrito = carritoService.getCarrito(session);
        try {
            DatosEnvio datos = new DatosEnvio();
            datos.setNombreCompleto(nombreCompleto);
            datos.setTelefono(telefono);
            datos.setEmailContacto(emailContacto);
            datos.setProvincia(provincia);
            datos.setCiudad(ciudad);
            datos.setCodigoPostal(codigoPostal);
            datos.setDireccionEnvio(direccionEnvio);
            datos.setNotasEnvio(notasEnvio);

            Pedido pedido = pedidoService.crearPendiente(usuario, carrito, datos);
            return "redirect:/checkout/pago/" + pedido.getId();
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito";
        }
    }

    @GetMapping("/checkout/pago/{id}")
    public String pago(@PathVariable Long id, Authentication auth, Model model,
                       RedirectAttributes ra) {
        Pedido pedido = pedidoService.obtener(id);
        if (!esPropietarioOAdmin(pedido, auth)) {
            ra.addFlashAttribute("error", "No tenés acceso a este pedido.");
            return "redirect:/mis-pedidos";
        }
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            return "redirect:/pedido/" + id;
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("transferenciaAlias", transferenciaAlias);
        model.addAttribute("transferenciaCbu", transferenciaCbu);
        model.addAttribute("transferenciaTitular", transferenciaTitular);
        model.addAttribute("whatsappUrl", buildWhatsappUrl(pedido));
        return "pago";
    }

    @PostMapping("/checkout/pago/{id}")
    public String procesarPago(@PathVariable Long id,
                               @RequestParam String numeroTarjeta,
                               Authentication auth,
                               HttpSession session,
                               Model model,
                               RedirectAttributes ra) {
        Pedido pedido = pedidoService.obtener(id);
        if (!esPropietarioOAdmin(pedido, auth)) {
            ra.addFlashAttribute("error", "No tenés acceso a este pedido.");
            return "redirect:/mis-pedidos";
        }
        if (numeroTarjeta.replaceAll("\\s", "").startsWith("0000")) {
            model.addAttribute("pedido", pedido);
            model.addAttribute("error", "Pago rechazado (tarjeta de prueba).");
            model.addAttribute("transferenciaAlias", transferenciaAlias);
            model.addAttribute("transferenciaCbu", transferenciaCbu);
            model.addAttribute("transferenciaTitular", transferenciaTitular);
            model.addAttribute("whatsappUrl", buildWhatsappUrl(pedido));
            return "pago";
        }
        try {
            pedidoService.confirmarPago(id);
        } catch (IllegalStateException e) {
            model.addAttribute("pedido", pedido);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("transferenciaAlias", transferenciaAlias);
            model.addAttribute("transferenciaCbu", transferenciaCbu);
            model.addAttribute("transferenciaTitular", transferenciaTitular);
            model.addAttribute("whatsappUrl", buildWhatsappUrl(pedido));
            return "pago";
        }
        carritoService.getCarrito(session).vaciar();
        return "redirect:/pedido/" + id + "?pagado=true";
    }

    @PostMapping("/checkout/pago/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth,
                           RedirectAttributes ra) {
        Pedido pedido = pedidoService.obtener(id);
        if (!esPropietarioOAdmin(pedido, auth)) {
            ra.addFlashAttribute("error", "No tenés acceso a este pedido.");
            return "redirect:/mis-pedidos";
        }
        try {
            pedidoService.cancelar(id);
            ra.addFlashAttribute("ok", "Pedido cancelado.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mis-pedidos";
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Authentication auth, Model model) {
        Usuario u = usuarioService.porEmail(auth.getName()).orElseThrow();
        List<Pedido> pedidos = pedidoService.porUsuario(u.getId());
        model.addAttribute("pedidos", pedidos);
        return "mis-pedidos";
    }

    @GetMapping("/pedido/{id}")
    public String ver(@PathVariable Long id,
                      @RequestParam(required = false) Boolean pagado,
                      Authentication auth,
                      Model model,
                      RedirectAttributes ra) {
        Pedido pedido = pedidoService.obtener(id);
        if (!esPropietarioOAdmin(pedido, auth)) {
            ra.addFlashAttribute("error", "No tenés permiso para ver este pedido.");
            return "redirect:/mis-pedidos";
        }
        if (pedido.getTienda() != null) {
            model.addAttribute("tiendaActual", pedido.getTienda());
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("pagado", Boolean.TRUE.equals(pagado));
        return "pedido-detalle";
    }

    private boolean esPropietarioOAdmin(Pedido pedido, Authentication auth) {
        Usuario actual = usuarioService.porEmail(auth.getName()).orElseThrow();
        if (actual.getRol() == Rol.ADMIN) return true;
        return pedido.getUsuario().getId().equals(actual.getId());
    }

    private String buildWhatsappUrl(Pedido pedido) {
        String msg = "Hola, quiero pagar el pedido #" + pedido.getId() + " de StyleHub. "
                + "Total: $" + pedido.getTotal() + ". "
                + "Cliente: " + safe(pedido.getNombreCompleto()) + ". "
                + "Envío: " + safe(pedido.getDireccionEnvio()) + ", "
                + safe(pedido.getCiudad()) + ", " + safe(pedido.getProvincia()) + ". "
                + "Voy a realizar una transferencia bancaria y adjunto comprobante.";
        try {
            String enc = URLEncoder.encode(msg, StandardCharsets.UTF_8)
                    .replace("+", "%20");
            return "https://wa.me/" + whatsappNumero + "?text=" + enc;
        } catch (Exception e) {
            return "https://wa.me/" + whatsappNumero;
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}