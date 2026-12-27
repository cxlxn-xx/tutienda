package ar.com.tienda.controller;

import ar.com.tienda.datos.RegistroVendedorForm;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.service.ProductoService;
import ar.com.tienda.service.RateLimitService;
import ar.com.tienda.service.TiendaService;
import ar.com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class RegistroVendedorController {

    private final RateLimitService rateLimitService;
    private final UsuarioService usuarioService;
    private final TiendaService tiendaService;
    private final ProductoService productoService;
    @GetMapping("/registro-vendedor")
    public String formulario(Model model) {
        model.addAttribute("form", new RegistroVendedorForm());
        return "registro-vendedor";
    }

    @PostMapping("/registro-vendedor")
    public String registrar(@Valid @ModelAttribute("form") RegistroVendedorForm form,
                            BindingResult result,
                            HttpServletRequest request,
                            RedirectAttributes ra,
                            Model model) {

        String ip = clientIp(request);

        if (rateLimitService.isRegistrationBlocked(ip)) {
            long min = Math.max(1, rateLimitService.minutesLeftForRegistration(ip));
            model.addAttribute("error",
                    "Demasiados registros desde tu conexión. Probá en " + min + " minuto(s).");
            return "registro-vendedor";
        }

        rateLimitService.recordRegistration(ip);

        if (!result.hasFieldErrors("slug") && !tiendaService.slugDisponible(form.getSlug())) {
            result.rejectValue("slug", "error.form",
                    "Ese slug ya está en uso. Elegí otro.");
        }
        if (result.hasErrors()) return "registro-vendedor";

        try {
            Usuario vendedor = usuarioService.registrarVendedor(
                    form.getNombre(), form.getEmail(), form.getPassword(),
                    form.getSlug(), form.getNombreTienda(),
                    form.getDescripcion(), form.getWhatsapp());
            Tienda nuevaTienda = tiendaService.porDueno(vendedor.getId());
            productoService.sembrarEjemplos(nuevaTienda);

            // Auto-login
            UserDetails userDetails = usuarioService.loadUserByUsername(vendedor.getEmail());
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
            request.getSession(true).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());

            ra.addFlashAttribute("ok",
                    "¡Tienda creada! Ya podés cargar productos y personalizarla.");
            return "redirect:/panel";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "registro-vendedor";
        }
    }

    private String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}