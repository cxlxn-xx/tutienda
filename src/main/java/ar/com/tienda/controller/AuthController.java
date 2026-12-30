package ar.com.tienda.controller;

import ar.com.tienda.datos.RegistroForm;
import ar.com.tienda.modelo.Usuario;
import ar.com.tienda.service.RateLimitService;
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
public class AuthController {

    private final UsuarioService usuarioService;
    private final RateLimitService rateLimitService;

    @GetMapping("/registro")
    public String formulario(Model model,
                             @RequestParam(required = false) String next) {
        model.addAttribute("form", new RegistroForm());
        model.addAttribute("next", next);
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form,
                            BindingResult result,
                            @RequestParam(required = false) String next,
                            HttpServletRequest request,
                            RedirectAttributes ra,
                            Model model) {

        String ip = clientIp(request);

        if (rateLimitService.isRegistrationBlocked(ip)) {
            long min = Math.max(1, rateLimitService.minutesLeftForRegistration(ip));
            model.addAttribute("error",
                    "Demasiados registros desde tu conexión. Probá en " + min + " minuto(s).");
            model.addAttribute("next", next);
            return "registro";
        }
        rateLimitService.recordRegistration(ip);

        if (!form.getPassword().equals(form.getConfirmarPassword())) {
            result.rejectValue("confirmarPassword", "error.form",
                    "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) {
            model.addAttribute("next", next);
            return "registro";
        }

        try {
            Usuario cliente = usuarioService.registrar(
                    form.getNombre(), form.getEmail(), form.getPassword());

            // Auto-login: deja al cliente logueado
            UserDetails userDetails = usuarioService.loadUserByUsername(cliente.getEmail());
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
            request.getSession(true).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext());

            // Si vino con next (ej: /t/estilo-cool), volver ahí
            if (next != null && next.startsWith("/") && !next.startsWith("//")) {
                return "redirect:" + next;
            }
            ra.addFlashAttribute("ok", "Cuenta creada. ¡Ya podés comprar!");
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("next", next);
            return "registro";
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