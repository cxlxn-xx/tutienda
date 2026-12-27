package ar.com.tienda.controller;

import ar.com.tienda.modelo.Plan;
import ar.com.tienda.modelo.SolicitudSuscripcion;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.service.SuscripcionService;
import ar.com.tienda.service.TiendaService;
import ar.com.tienda.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/panel/suscripcion")
@RequiredArgsConstructor
public class PanelSuscripcionController {

    private final SuscripcionService suscripcionService;
    private final TiendaService tiendaService;
    private final UsuarioService usuarioService;

    private Tienda miTienda(Authentication auth) {
        Usuario u = usuarioService.porEmail(auth.getName()).orElseThrow();
        return tiendaService.porDueno(u.getId());
    }

    @GetMapping
    public String ver(Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        SolicitudSuscripcion pendiente = suscripcionService.pendienteDeTienda(tienda.getId());
        model.addAttribute("tienda", tienda);
        model.addAttribute("solicitudPendiente", pendiente);
        model.addAttribute("solicitudes", suscripcionService.listarPorTienda(tienda.getId()));
        return "panel/suscripcion";
    }

    @PostMapping
    public String solicitar(@RequestParam String plan,
                            @RequestParam(required = false) String comprobanteUrl,
                            @RequestParam(required = false) String comentario,
                            Authentication auth,
                            RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            suscripcionService.crear(tienda.getId(), Plan.valueOf(plan), comprobanteUrl, comentario);
            ra.addFlashAttribute("ok", "Solicitud enviada. El admin la va a revisar pronto.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/panel/suscripcion";
    }
}