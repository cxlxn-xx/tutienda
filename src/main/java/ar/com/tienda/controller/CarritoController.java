package ar.com.tienda.controller;

import ar.com.tienda.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping
    public String ver(HttpSession session, Model model) {
        model.addAttribute("items", carritoService.getItems(session));
        model.addAttribute("total", carritoService.getTotal(session));
        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Long varianteId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          HttpSession session,
                          RedirectAttributes ra) {
        carritoService.agregar(session, varianteId, Math.max(1, cantidad));
        ra.addFlashAttribute("ok", "Producto agregado al carrito");
        return "redirect:/carrito";
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Long varianteId,
                             @RequestParam int cantidad,
                             HttpSession session) {
        carritoService.actualizar(session, varianteId, cantidad);
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long varianteId, HttpSession session) {
        carritoService.eliminar(session, varianteId);
        return "redirect:/carrito";
    }
}