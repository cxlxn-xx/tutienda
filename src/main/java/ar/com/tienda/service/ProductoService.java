package ar.com.tienda.service;
import ar.com.tienda.modelo.Categoria;
import ar.com.tienda.modelo.Producto;
import ar.com.tienda.modelo.Tienda;
import ar.com.tienda.modelo.Variante;
import ar.com.tienda.repository.CategoriaRepository;
import ar.com.tienda.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public Page<Producto> buscar(String q, Long categoriaId, String talle, int page, int size) {
        String texto = (q == null) ? "" : q.trim();
        String t = (talle == null || talle.isBlank()) ? null : talle;
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        return productoRepository.buscar(texto, categoriaId, t, pageable);
    }

    public List<Producto> listarTodos() { return productoRepository.findAll(); }
    public List<Producto> destacados()  { return productoRepository.findTop8ByOrderByIdDesc(); }
    public List<String> talles()        { return productoRepository.tallesDisponibles(); }

    public Producto obtener(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto inexistente: " + id));
    }

    @Transactional
    public Producto guardar(Producto producto) {
        if (producto.getCategoria() != null && producto.getCategoria().getId() != null) {
            Categoria c = categoriaRepository.findById(producto.getCategoria().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoría inexistente"));
            producto.setCategoria(c);
        }
        for (Variante v : producto.getVariantes()) v.setProducto(producto);
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) { productoRepository.deleteById(id); }

    public static List<Variante> parsearVariantes(String texto) {
        List<Variante> resultado = new ArrayList<>();
        if (texto == null || texto.isBlank()) return resultado;
        String[] lineas = texto.split("\\r?\\n");
        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i].trim();
            if (linea.isEmpty()) continue;
            String[] partes = linea.split("\\|");
            if (partes.length != 3) throw new IllegalArgumentException(
                    "Línea " + (i + 1) + ": formato inválido (talle|color|stock)");
            try {
                Variante v = new Variante();
                v.setTalle(partes[0].trim());
                v.setColor(partes[1].trim());
                v.setStock(Integer.parseInt(partes[2].trim()));
                resultado.add(v);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Línea " + (i + 1) + ": stock debe ser un número");
            }
        }
        return resultado;
    }

    public static String serializarVariantes(List<Variante> variantes) {
        StringBuilder sb = new StringBuilder();
        for (Variante v : variantes) {
            sb.append(v.getTalle()).append("|")
                    .append(v.getColor()).append("|")
                    .append(v.getStock()).append("\n");
        }
        return sb.toString().trim();
    }
    public Page<Producto> buscarEnTienda(Long tiendaId, String q, Long categoriaId, String talle, int page, int size) {
        String texto = (q == null) ? "" : q.trim();
        String t = (talle == null || talle.isBlank()) ? null : talle;
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size));
        return productoRepository.buscarEnTienda(tiendaId, texto, categoriaId, t, pageable);
    }

    public List<Producto> listarPorTienda(Long tiendaId) {
        return productoRepository.findByTiendaId(tiendaId);
    }

    public List<Producto> destacadosDeTienda(Long tiendaId) {
        return productoRepository.findByTiendaIdOrderByIdDesc(tiendaId);
    }

    public List<String> tallesDeTienda(Long tiendaId) {
        return productoRepository.tallesDisponiblesDeTienda(tiendaId);
    }
    @Transactional
    public Producto guardarParaTienda(Producto producto, Tienda tienda) {
        producto.setTienda(tienda);
        return guardar(producto);
    }

    public Producto obtenerDeTienda(Long tiendaId, Long productoId) {
        Producto p = obtener(productoId);
        if (p.getTienda() == null || !p.getTienda().getId().equals(tiendaId)) {
            throw new IllegalArgumentException("Producto inexistente en esta tienda: " + productoId);
        }
        return p;
    }
    @Transactional
    public void sembrarEjemplos(Tienda tienda) {
        if (tienda == null || tienda.getId() == null) return;
        if (!productoRepository.findByTiendaId(tienda.getId()).isEmpty()) return;

        Categoria cat = categoriaRepository.findAll().stream().findFirst().orElse(null);
        if (cat == null) return;

        String slug = tienda.getSlug();

        Producto p1 = new Producto();
        p1.setTienda(tienda);
        p1.setNombre("Producto de ejemplo 1");
        p1.setDescripcion("Este es un producto de ejemplo. Editalo desde tu panel.");
        p1.setPrecio(new java.math.BigDecimal("8500"));
        p1.setImagenUrl("https://picsum.photos/seed/" + slug + "-1/600/700");
        p1.setCategoria(cat);
        p1.getVariantes().add(variante(p1, "S", "Negro", 5));
        p1.getVariantes().add(variante(p1, "M", "Blanco", 5));
        productoRepository.save(p1);

        Producto p2 = new Producto();
        p2.setTienda(tienda);
        p2.setNombre("Producto de ejemplo 2");
        p2.setDescripcion("Podés borrar estos productos cuando cargues los tuyos.");
        p2.setPrecio(new java.math.BigDecimal("12000"));
        p2.setImagenUrl("https://picsum.photos/seed/" + slug + "-2/600/700");
        p2.setCategoria(cat);
        p2.getVariantes().add(variante(p2, "Único", "Natural", 8));
        productoRepository.save(p2);

        Producto p3 = new Producto();
        p3.setTienda(tienda);
        p3.setNombre("Producto de ejemplo 3");
        p3.setDescripcion("Así se van a ver tus productos en tu vidriera.");
        p3.setPrecio(new java.math.BigDecimal("4500"));
        p3.setImagenUrl("https://picsum.photos/seed/" + slug + "-3/600/700");
        p3.setCategoria(cat);
        p3.getVariantes().add(variante(p3, "M", "Azul", 4));
        productoRepository.save(p3);
    }

    private Variante variante(Producto producto, String talle, String color, int stock) {
        Variante v = new Variante();
        v.setProducto(producto);
        v.setTalle(talle);
        v.setColor(color);
        v.setStock(stock);
        return v;
    }
}
