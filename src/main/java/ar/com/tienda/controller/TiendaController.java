package ar.com.tienda.controller;

import ar.com.tienda.modelo.Producto;
import ar.com.tienda.modelo.Rol;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.service.CategoriaService;
import ar.com.tienda.service.ProductoService;
import ar.com.tienda.service.TiendaService;
import ar.com.tienda.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/t/{slug}")
@RequiredArgsConstructor
public class TiendaController {

    private final TiendaService tiendaService;
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String home(@PathVariable String slug,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false) Long categoria,
                       @RequestParam(required = false) String talle,
                       @RequestParam(defaultValue = "0") int page,
                       Authentication auth,
                       Model model) {
        Tienda tienda = tiendaService.porSlug(slug);

        boolean esDueno = false;
        boolean esVendedor = false;
        if (auth != null) {
            Usuario u = usuarioService.porEmail(auth.getName()).orElse(null);
            if (u != null) {
                esVendedor = (u.getRol() == Rol.VENDEDOR);
                esDueno = (u.getRol() == Rol.VENDEDOR)
                        && tienda.getDueno().getId().equals(u.getId());
            }
        }

        // Si es vendedor de OTRA tienda, lo mando a su panel
        if (esVendedor && !esDueno) {
            return "redirect:/panel";
        }

        Page<Producto> productos = productoService
                .buscarEnTienda(tienda.getId(), q, categoria, talle, page, 12);

        model.addAttribute("tiendaActual", tienda);
        model.addAttribute("esDueno", esDueno);
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("talles", productoService.tallesDeTienda(tienda.getId()));
        model.addAttribute("q", q);
        model.addAttribute("categoria", categoria);
        model.addAttribute("talle", talle);
        model.addAttribute("page", page);
        return "tienda";
    }

    @GetMapping("/producto/{id}")
    public String producto(@PathVariable String slug, @PathVariable Long id,
                           Authentication auth, Model model) {
        Tienda tienda = tiendaService.porSlug(slug);
        Producto p = productoService.obtener(id);
        if (p.getTienda() == null || !p.getTienda().getId().equals(tienda.getId())) {
            throw new IllegalArgumentException("Producto inexistente en esta tienda: " + id);
        }
        boolean esDueno = false;
        if (auth != null) {
            Usuario u = usuarioService.porEmail(auth.getName()).orElse(null);
            if (u != null && u.getRol() == Rol.VENDEDOR) {
                esDueno = tienda.getDueno().getId().equals(u.getId());
                if (!esDueno) return "redirect:/panel";
            }
        }
        model.addAttribute("tiendaActual", tienda);
        model.addAttribute("esDueno", esDueno);
        model.addAttribute("producto", p);
        return "producto";
    }
}