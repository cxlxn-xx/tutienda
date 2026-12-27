package ar.com.tienda.controller;

import ar.com.tienda.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PasswordController {

    private final PasswordResetService resetService;

    @GetMapping("/olvide-password")
    public String forgotForm() {
        return "olvide-password";
    }

    @PostMapping("/olvide-password")
    public String forgotSubmit(@RequestParam String email, RedirectAttributes ra) {
        resetService.solicitar(email);
        ra.addFlashAttribute("ok",
                "Si el email está registrado, te enviamos un link para restablecer tu contraseña.");
        return "redirect:/olvide-password";
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam(required = false) String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetSubmit(@RequestParam String token,
                              @RequestParam String password,
                              @RequestParam String confirmarPassword,
                              RedirectAttributes ra,
                              Model model) {
        if (password == null || password.length() < 6) {
            model.addAttribute("token", token);
            model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "reset-password";
        }
        if (!password.equals(confirmarPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Las contraseñas no coinciden.");
            return "reset-password";
        }
        boolean ok = resetService.cambiarPassword(token, password);
        if (!ok) {
            model.addAttribute("error", "El link es inválido o venció. Pedí uno nuevo.");
            return "reset-password";
        }
        ra.addFlashAttribute("ok", "Contraseña actualizada. Ya podés iniciar sesión.");
        return "redirect:/login";
    }
}
