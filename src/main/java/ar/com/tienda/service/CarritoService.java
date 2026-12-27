package ar.com.tienda.service;

import ar.com.tienda.modelo.Carrito;
import ar.com.tienda.modelo.ItemCarrito;
import ar.com.tienda.repository.VarianteRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarritoService {

    public static final String SESSION_KEY = "carrito";

    private final VarianteRepository varianteRepository;

    // ---------- Carrito global ----------

    public Carrito getCarrito(HttpSession session) {
        return getOrCreate(session, SESSION_KEY);
    }

    public void agregar(HttpSession session, Long varianteId, int cantidad) {
        getCarrito(session).agregar(varianteId, cantidad);
    }

    public void actualizar(HttpSession session, Long varianteId, int cantidad) {
        getCarrito(session).actualizar(varianteId, cantidad);
    }

    public void eliminar(HttpSession session, Long varianteId) {
        getCarrito(session).eliminar(varianteId);
    }

    public List<ItemCarrito> getItems(HttpSession session) {
        return getItemsByKey(session, SESSION_KEY);
    }

    public BigDecimal getTotal(HttpSession session) {
        return getTotalByKey(session, SESSION_KEY);
    }

    // ---------- Carrito por tienda ----------

    private String keyTienda(String slug) {
        return SESSION_KEY + "_" + slug;
    }

    public Carrito getCarrito(HttpSession session, String slug) {
        return getOrCreate(session, keyTienda(slug));
    }

    public void agregar(HttpSession session, String slug, Long varianteId, int cantidad) {
        getCarrito(session, slug).agregar(varianteId, cantidad);
    }

    public void actualizar(HttpSession session, String slug, Long varianteId, int cantidad) {
        getCarrito(session, slug).actualizar(varianteId, cantidad);
    }

    public void eliminar(HttpSession session, String slug, Long varianteId) {
        getCarrito(session, slug).eliminar(varianteId);
    }

    public List<ItemCarrito> getItems(HttpSession session, String slug) {
        return getItemsByKey(session, keyTienda(slug));
    }

    public BigDecimal getTotal(HttpSession session, String slug) {
        return getTotalByKey(session, keyTienda(slug));
    }

    // ---------- Helpers ----------

    private Carrito getOrCreate(HttpSession session, String key) {
        Carrito carrito = (Carrito) session.getAttribute(key);
        if (carrito == null) {
            carrito = new Carrito();
            session.setAttribute(key, carrito);
        }
        return carrito;
    }

    private List<ItemCarrito> getItemsByKey(HttpSession session, String key) {
        List<ItemCarrito> items = new ArrayList<>();
        getOrCreate(session, key).getItems().forEach((varianteId, cant) -> {
            varianteRepository.findById(varianteId)
                    .ifPresent(v -> items.add(new ItemCarrito(v, cant)));
        });
        return items;
    }

    private BigDecimal getTotalByKey(HttpSession session, String key) {
        return getItemsByKey(session, key).stream()
                .map(ItemCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}