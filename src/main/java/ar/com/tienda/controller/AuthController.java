package ar.com.tienda.controller;

import ar.com.tienda.datos.RegistroForm;
import ar.com.tienda.service.RateLimitService;
import ar.com.tienda.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public String formulario(Model model) {
        model.addAttribute("form", new RegistroForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form,
                            BindingResult result,
                            HttpServletRequest request,
                            RedirectAttributes ra,
                            Model model) {

        String ip = clientIp(request);

        if (rateLimitService.isRegistrationBlocked(ip)) {
            long min = Math.max(1, rateLimitService.minutesLeftForRegistration(ip));
            model.addAttribute("error",
                    "Demasiados registros desde tu conexión. Probá en " + min + " minuto(s).");
            return "registro";
        }

        rateLimitService.recordRegistration(ip);

        if (!form.getPassword().equals(form.getConfirmarPassword())) {
            result.rejectValue("confirmarPassword", "error.form",
                    "Las contraseñas no coinciden");
        }
        if (result.hasErrors()) return "registro";

        try {
            usuarioService.registrar(form.getNombre(), form.getEmail(), form.getPassword());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }

        ra.addFlashAttribute("ok", "Cuenta creada. ¡Ya podés iniciar sesión!");
        return "redirect:/login";
    }

    private String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}