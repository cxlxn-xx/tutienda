package ar.com.tienda.config;

import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.service.TiendaService;
import ar.com.tienda.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class TiendaAdvice {

    private final UsuarioService usuarioService;
    private final TiendaService tiendaService;

    @ModelAttribute("miTienda")
    public Tienda miTienda(Authentication auth) {
        if (auth == null) return null;
        return usuarioService.porEmail(auth.getName())
                .flatMap(u -> tiendaService.porDuenoOptional(u.getId()))
                .orElse(null);
    }
}
