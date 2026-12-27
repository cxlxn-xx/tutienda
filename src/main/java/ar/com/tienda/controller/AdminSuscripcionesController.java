package ar.com.tienda.controller;

import ar.com.tienda.modelo.EstadoSolicitud;
import ar.com.tienda.service.SuscripcionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/suscripciones")
@RequiredArgsConstructor
public class AdminSuscripcionesController {

    private final SuscripcionService suscripcionService;

    @GetMapping
    public String listar(@RequestParam(required = false) EstadoSolicitud estado, Model model) {
        model.addAttribute("solicitudes",
                estado == null ? suscripcionService.listarTodas()
                        : suscripcionService.listarPorEstado(estado));
        model.addAttribute("estadoSeleccionado", estado);
        return "admin/suscripciones";
    }

    @PostMapping("/{id}/aprobar")
    public String aprobar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            suscripcionService.aprobar(id);
            ra.addFlashAttribute("ok", "Solicitud aprobada. Plan y vencimiento actualizados.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/suscripciones";
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
                           @RequestParam(required = false) String motivo,
                           RedirectAttributes ra) {
        try {
            suscripcionService.rechazar(id, motivo);
            ra.addFlashAttribute("ok", "Solicitud rechazada.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/suscripciones";
    }
}