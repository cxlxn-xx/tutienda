package ar.com.tienda.controller;

import ar.com.tienda.modelo.Plan;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.service.TiendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tiendas")
@RequiredArgsConstructor
public class AdminTiendasController {

    private final TiendaService tiendaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tiendas", tiendaService.listarTodas());
        model.addAttribute("planes", Plan.values());
        return "admin/tiendas";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, RedirectAttributes ra) {
        Tienda t = tiendaService.obtener(id);
        t.setActiva(true);
        tiendaService.guardar(t);
        ra.addFlashAttribute("ok", "Tienda activada.");
        return "redirect:/admin/tiendas";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, RedirectAttributes ra) {
        Tienda t = tiendaService.obtener(id);
        t.setActiva(false);
        tiendaService.guardar(t);
        ra.addFlashAttribute("ok", "Tienda desactivada.");
        return "redirect:/admin/tiendas";
    }

    @PostMapping("/{id}/plan")
    public String cambiarPlan(@PathVariable Long id,
                              @RequestParam Plan plan,
                              RedirectAttributes ra) {
        Tienda t = tiendaService.obtener(id);
        t.setPlan(plan);
        tiendaService.guardar(t);
        ra.addFlashAttribute("ok", "Plan cambiado a " + plan + ".");
        return "redirect:/admin/tiendas";
    }
}