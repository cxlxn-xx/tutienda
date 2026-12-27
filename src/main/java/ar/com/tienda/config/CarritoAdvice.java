package ar.com.tienda.config;

import ar.com.tienda.service.CarritoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class CarritoAdvice {

    private final CarritoService carritoService;

    @ModelAttribute("carritoCantidad")
    public int carritoCantidad(HttpSession session, HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith("/t/")) {
            String[] partes = uri.split("/");
            if (partes.length >= 3) {
                String slug = partes[2];
                return carritoService.getCarrito(session, slug).getItems().values()
                        .stream().mapToInt(Integer::intValue).sum();
            }
        }
        return carritoService.getCarrito(session).getItems().values()
                .stream().mapToInt(Integer::intValue).sum();
    }
}