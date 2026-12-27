package ar.com.tienda.controller;

import ar.com.tienda.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TiendaService tiendaService;
    private final ProductoService productoService;
    private final PedidoService pedidoService;
    private final UsuarioService usuarioService;
    private final SuscripcionService suscripcionService;
    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        var tiendas = tiendaService.listarTodas();


        model.addAttribute("solicitudesPendientes", suscripcionService.cantidadPendientes());
        model.addAttribute("totalTiendas", tiendas.size());
        model.addAttribute("tiendasActivas",
                tiendas.stream().filter(t -> t.isActiva()).count());
        model.addAttribute("totalVendedores", usuarioService.countVendedores());
        model.addAttribute("totalProductos", productoService.listarTodos().size());
        model.addAttribute("totalPedidos", pedidoService.listarTodos().size());
        model.addAttribute("ultimasTiendas", tiendas.stream()
                .sorted((a, b) -> b.getFechaAlta().compareTo(a.getFechaAlta()))
                .limit(8)
                .toList());

        return "admin/dashboard";
    }
}