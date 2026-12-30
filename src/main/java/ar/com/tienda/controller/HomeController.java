package ar.com.tienda.controller;

import ar.com.tienda.modelo.Rol;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.service.ProductoService;
import ar.com.tienda.service.TiendaService;
import ar.com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductoService productoService;
    private final TiendaService tiendaService;
    private final UsuarioService usuarioService;

    @GetMapping("/")
    public String index(Authentication auth, Model model) {
        if (auth != null) {
            Usuario u = usuarioService.porEmail(auth.getName()).orElse(null);
            if (u != null && u.getRol() == Rol.VENDEDOR) {
                return "redirect:/panel";
            }
        }
        model.addAttribute("destacados", productoService.destacados());
        model.addAttribute("tiendas", tiendaService.listarActivas());
        return "index";
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model,
                        @RequestParam(required = false) String next) {
        Object msg = session.getAttribute("LOGIN_ERROR_MSG");
        if (msg != null) {
            model.addAttribute("loginError", msg.toString());
            session.removeAttribute("LOGIN_ERROR_MSG");
        }
        model.addAttribute("next", next);
        return "login";
    }
}