package ar.com.tienda.controller;

import ar.com.tienda.modelo.Producto;
import ar.com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class CatalogoController {

    private final ProductoService productoService;

    // El catálogo global ya no se usa: cada tienda tiene su propia vidriera.
    @GetMapping("/catalogo")
    public String catalogo() {
        return "redirect:/";
    }

    // Si alguien entra a /producto/{id}, lo manda a la tienda dueña del producto.
    @GetMapping("/producto/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Producto p = productoService.obtener(id);
        if (p.getTienda() != null) {
            return "redirect:/t/" + p.getTienda().getSlug() + "/producto/" + id;
        }
        model.addAttribute("producto", p);
        return "producto";
    }
}