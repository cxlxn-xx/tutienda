package ar.com.tienda.controller;

import ar.com.tienda.datos.ProductoForm;
import ar.com.tienda.modelo.*;
import ar.com.tienda.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;

@Controller
@RequestMapping("/panel")
@RequiredArgsConstructor
public class PanelController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final PedidoService pedidoService;
    private final TiendaService tiendaService;
    private final UsuarioService usuarioService;
    private final FileStorageService fileStorage;
    @Value("${app.url.base:http://localhost:8080}")
    private String appUrlBase;
    private Tienda miTienda(Authentication auth) {
        Usuario u = usuarioService.porEmail(auth.getName()).orElseThrow();
        return tiendaService.porDueno(u.getId());
    }

    private void validarLimitePlan(Tienda tienda) {
        int max = tienda.getPlan().maxProductos();
        if (max < 0) return; // ilimitado
        long actuales = productoService.listarPorTienda(tienda.getId()).size();
        if (actuales >= max) {
            throw new IllegalStateException(
                    "Alcanzaste el límite de " + max + " productos del plan " + tienda.getPlan()
                            + ". Actualizá tu plan para cargar más.");
        }
    }

    // ---------- Dashboard ----------

    @GetMapping({"", "/"})
    public String dashboard(Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        model.addAttribute("tienda", tienda);
        model.addAttribute("totalProductos", productoService.listarPorTienda(tienda.getId()).size());
        model.addAttribute("totalPedidos", pedidoService.listarPorTienda(tienda.getId()).size());
        model.addAttribute("pedidosPendientes", pedidoService.countPendientesDeTienda(tienda.getId()));
        model.addAttribute("pedidosConfirmados", pedidoService.countConfirmadosDeTienda(tienda.getId()));
        model.addAttribute("ingresos", pedidoService.calcularIngresosDeTienda(tienda.getId()));
        model.addAttribute("ultimosPedidos",
                pedidoService.listarPorTienda(tienda.getId()).stream().limit(5).toList());
        model.addAttribute("linkTienda", appUrlBase + "/t/" + tienda.getSlug());
        return "panel/dashboard";
    }

    // ---------- Productos ----------

    @GetMapping("/productos")
    public String productos(Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        model.addAttribute("tienda", tienda);
        model.addAttribute("productos", productoService.listarPorTienda(tienda.getId()));
        return "panel/productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Authentication auth, Model model, RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            validarLimitePlan(tienda);
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/planes";
        }
        ProductoForm form = new ProductoForm();
        form.setVariantesTexto("M|Negro|10\nL|Negro|10");
        model.addAttribute("tienda", tienda);
        model.addAttribute("form", form);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("editando", false);
        return "panel/producto-form";
    }

    @GetMapping("/productos/{id}/editar")
    public String editarProducto(@PathVariable Long id, Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        Producto p = productoService.obtenerDeTienda(tienda.getId(), id);
        ProductoForm form = new ProductoForm();
        form.setId(p.getId());
        form.setNombre(p.getNombre());
        form.setDescripcion(p.getDescripcion());
        form.setPrecio(p.getPrecio());
        form.setImagenUrl(p.getImagenUrl());
        form.setCategoriaId(p.getCategoria().getId());
        form.setVariantesTexto(ProductoService.serializarVariantes(p.getVariantes()));
        model.addAttribute("tienda", tienda);
        model.addAttribute("form", form);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("editando", true);
        return "panel/producto-form";
    }

    @PostMapping("/productos")
    public String guardarProducto(@Valid @ModelAttribute("form") ProductoForm form,
                                  BindingResult result,
                                  @RequestParam(value = "imagenArchivo", required = false) MultipartFile imagenArchivo,
                                  Authentication auth,
                                  Model model,
                                  RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);

        if (form.getId() == null) {
            try {
                validarLimitePlan(tienda);
            } catch (IllegalStateException e) {
                ra.addFlashAttribute("error", e.getMessage());
                return "redirect:/planes";
            }
        }

        // Si subieron archivo, usarlo; si no, mantener la URL del campo de texto
        String imagenUrlFinal = form.getImagenUrl();
        if (imagenArchivo != null && !imagenArchivo.isEmpty()) {
            try {
                String url = fileStorage.guardar(imagenArchivo);
                if (url != null) {
                    imagenUrlFinal = url;
                    form.setImagenUrl(url); // para que se conserve si hay errores de validación
                }
            } catch (Exception e) {
                result.rejectValue("imagenUrl", "error.form",
                        "No se pudo subir la imagen: " + e.getMessage());
            }
        }

        List<Variante> variantes = null;
        try {
            variantes = ProductoService.parsearVariantes(form.getVariantesTexto());
        } catch (IllegalArgumentException e) {
            result.rejectValue("variantesTexto", "error.form", e.getMessage());
        }
        if (result.hasErrors() || variantes == null) {
            model.addAttribute("tienda", tienda);
            model.addAttribute("categorias", categoriaService.listar());
            model.addAttribute("editando", form.getId() != null);
            return "panel/producto-form";
        }

        Producto producto = (form.getId() == null)
                ? new Producto()
                : productoService.obtenerDeTienda(tienda.getId(), form.getId());

        producto.setNombre(form.getNombre());
        producto.setDescripcion(form.getDescripcion());
        producto.setPrecio(form.getPrecio());
        producto.setImagenUrl(imagenUrlFinal);

        Categoria c = new Categoria();
        c.setId(form.getCategoriaId());
        producto.setCategoria(c);

        producto.getVariantes().clear();
        producto.getVariantes().addAll(variantes);

        productoService.guardarParaTienda(producto, tienda);
        ra.addFlashAttribute("ok", "Producto guardado correctamente.");
        return "redirect:/panel/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminarProducto(@PathVariable Long id, Authentication auth,
                                   RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            Producto p = productoService.obtenerDeTienda(tienda.getId(), id);
            productoService.eliminar(p.getId());
            ra.addFlashAttribute("ok", "Producto eliminado.");
        } catch (Exception e) {
            ra.addFlashAttribute("error",
                    "No se puede eliminar: el producto tiene pedidos asociados.");
        }
        return "redirect:/panel/productos";
    }

    // ---------- Pedidos ----------

    @GetMapping("/pedidos")
    public String pedidos(@RequestParam(required = false) EstadoPedido estado,
                          @RequestParam(defaultValue = "0") int page,
                          Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        Pageable pageable = PageRequest.of(Math.max(0, page), 15);
        model.addAttribute("tienda", tienda);
        model.addAttribute("pedidos",
                pedidoService.porEstadoPaginadoDeTienda(tienda.getId(), estado, pageable));
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("page", page);
        return "panel/pedidos";
    }

    @GetMapping("/pedidos/{id}")
    public String verPedido(@PathVariable Long id, Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        Pedido pedido = pedidoService.obtenerDeTienda(tienda.getId(), id);
        model.addAttribute("tienda", tienda);
        model.addAttribute("pedido", pedido);
        model.addAttribute("estados", EstadoPedido.values());
        return "panel/pedido-detalle";
    }

    @PostMapping("/pedidos/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam EstadoPedido estado,
                                Authentication auth,
                                RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            pedidoService.obtenerDeTienda(tienda.getId(), id);
            pedidoService.cambiarEstado(id, estado);
            ra.addFlashAttribute("ok", "Estado actualizado a " + estado + ".");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", "Pedido inexistente en tu tienda.");
        }
        return "redirect:/panel/pedidos/" + id;
    }

    // ---------- Datos de la tienda ----------

    @GetMapping("/tienda")

    public String editarTienda(Authentication auth, Model model) {
        Tienda tienda = miTienda(auth);
        model.addAttribute("tienda", tienda);
        model.addAttribute("linkTienda", appUrlBase + "/t/" + tienda.getSlug());
        return "panel/tienda";
    }

    @PostMapping("/tienda")
    public String guardarTienda(@RequestParam String nombre,
                                @RequestParam(required = false) String descripcion,
                                @RequestParam(required = false) String whatsapp,
                                @RequestParam(required = false) String instagram,
                                @RequestParam(required = false) String logoUrl,
                                @RequestParam(required = false) String bannerUrl,
                                @RequestParam(required = false) String colorPrimario,
                                @RequestParam(required = false) String sobreNosotros,
                                @RequestParam(required = false) String horarioAtencion,
                                @RequestParam(required = false) String ubicacion,
                                @RequestParam(required = false) String emailContacto,
                                @RequestParam(required = false) String infoPagoEnvio,
                                Authentication auth,
                                RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        tienda.setNombre(nombre);
        tienda.setDescripcion(descripcion);
        tienda.setWhatsapp(whatsapp);
        tienda.setInstagram(instagram);
        tienda.setLogoUrl(logoUrl);
        tienda.setBannerUrl(bannerUrl);
        if (colorPrimario != null && colorPrimario.matches("^#[0-9a-fA-F]{6}$")) {
            tienda.setColorPrimario(colorPrimario);
        }
        tienda.setSobreNosotros(sobreNosotros);
        tienda.setHorarioAtencion(horarioAtencion);
        tienda.setUbicacion(ubicacion);
        tienda.setEmailContacto(emailContacto);
        tienda.setInfoPagoEnvio(infoPagoEnvio);
        tiendaService.guardar(tienda);
        ra.addFlashAttribute("ok", "Datos de la tienda actualizados.");
        return "redirect:/panel/tienda";
    }

    // ---------- Subida de logo y banner ----------

    @PostMapping("/tienda/logo")
    public String subirLogo(@RequestParam("archivo") MultipartFile archivo,
                            Authentication auth, RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            String url = fileStorage.guardar(archivo);
            if (url != null) {
                tienda.setLogoUrl(url);
                tiendaService.guardar(tienda);
                ra.addFlashAttribute("ok", "Logo actualizado.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/panel/tienda";
    }

    @PostMapping("/tienda/banner")
    public String subirBanner(@RequestParam("archivo") MultipartFile archivo,
                              Authentication auth, RedirectAttributes ra) {
        Tienda tienda = miTienda(auth);
        try {
            String url = fileStorage.guardar(archivo);
            if (url != null) {
                tienda.setBannerUrl(url);
                tiendaService.guardar(tienda);
                ra.addFlashAttribute("ok", "Banner actualizado.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/panel/tienda";
    }
}