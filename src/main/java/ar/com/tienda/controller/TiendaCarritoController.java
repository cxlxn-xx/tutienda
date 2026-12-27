package ar.com.tienda.controller;

import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Variante;
import ar.com.tienda.repository.VarianteRepository;
import ar.com.tienda.service.CarritoService;
import ar.com.tienda.service.TiendaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/t/{slug}/carrito")
@RequiredArgsConstructor
public class TiendaCarritoController {

    private final TiendaService tiendaService;
    private final CarritoService carritoService;
    private final VarianteRepository varianteRepository;

    @GetMapping
    public String ver(@PathVariable String slug, HttpSession session, Model model) {
        Tienda tienda = tiendaService.porSlug(slug);
        model.addAttribute("tiendaActual", tienda);
        model.addAttribute("items", carritoService.getItems(session, slug));
        model.addAttribute("total", carritoService.getTotal(session, slug));
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@PathVariable String slug,
                          @RequestParam(required = false) Long varianteId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          HttpSession session,
                          RedirectAttributes ra) {
        Tienda tienda = tiendaService.porSlug(slug);
        if (varianteId == null) {
            ra.addFlashAttribute("error", "Elegí un talle/color antes de agregar.");
            return "redirect:/t/" + slug;
        }
        Variante v = varianteRepository.findById(varianteId).orElse(null);
        if (v == null || v.getProducto() == null || v.getProducto().getTienda() == null
                || !v.getProducto().getTienda().getId().equals(tienda.getId())) {
            ra.addFlashAttribute("error", "El producto no pertenece a esta tienda.");
            return "redirect:/t/" + slug;
        }
        carritoService.agregar(session, slug, varianteId, Math.max(1, cantidad));
        ra.addFlashAttribute("ok", "Producto agregado al carrito");
        return "redirect:/t/" + slug + "/carrito";
    }

    @PostMapping("/actualizar")
    public String actualizar(@PathVariable String slug,
                             @RequestParam Long varianteId,
                             @RequestParam int cantidad,
                             HttpSession session) {
        carritoService.actualizar(session, slug, varianteId, cantidad);
        return "redirect:/t/" + slug + "/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminar(@PathVariable String slug,
                           @RequestParam Long varianteId,
                           HttpSession session) {
        carritoService.eliminar(session, slug, varianteId);
        return "redirect:/t/" + slug + "/carrito";
    }
}