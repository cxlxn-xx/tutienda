package ar.com.tienda.config;

import ar.com.tienda.modelo.*;
import ar.com.tienda.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final TiendaRepository tiendaRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            Usuario admin = crearUsuarioSiFalta("Administrador", "admin@stylehub.com", "admin123", Rol.ADMIN);
            crearUsuarioSiFalta("Cliente Demo", "cliente@stylehub.com", "cliente123", Rol.CLIENTE);
            Usuario vendedor1 = crearUsuarioSiFalta("Vendedor StyleHub", "vendedor@stylehub.com", "vendedor123", Rol.VENDEDOR);
            Usuario vendedor2 = crearUsuarioSiFalta("Vendedora Urbana", "urbana@stylehub.com", "urbana123", Rol.VENDEDOR);

            Tienda stylehub = crearTiendaSiFalta("stylehub", "StyleHub", vendedor1,
                    "Moda urbana y básicos para todos los días.", "5491112345678");
            Tienda urbana = crearTiendaSiFalta("urbana", "Urbana", vendedor2,
                    "Prendas streetwear y accesorios.", "5491198765432");

            if (categoriaRepository.count() == 0) {
                Categoria mujer = cat("Mujer", "Prendas para mujer");
                Categoria hombre = cat("Hombre", "Prendas para hombre");
                Categoria ninos = cat("Niños", "Prendas infantiles");
                Categoria acc = cat("Accesorios", "Complementos y accesorios");

                prod(stylehub, "Camisa Oversize", "Camisa de algodón, corte holgado.",
                        "15000", "https://picsum.photos/seed/sh1/600/700", mujer,
                        v("S", "Blanco", 3), v("M", "Blanco", 5), v("L", "Blanco", 2));
                prod(stylehub, "Pantalón Cargo", "Pantalón con bolsillos laterales.",
                        "22000", "https://picsum.photos/seed/sh2/600/700", hombre,
                        v("M", "Beige", 3), v("L", "Beige", 2));
                prod(stylehub, "Buzo Canguro", "Buzo de frisa con capucha.",
                        "18500", "https://picsum.photos/seed/sh3/600/700", hombre,
                        v("S", "Gris", 4), v("M", "Gris", 2), v("L", "Negro", 2));
                prod(stylehub, "Vestido Midi", "Vestido midi floreado.",
                        "25000", "https://picsum.photos/seed/sh4/600/700", mujer,
                        v("S", "Azul", 2), v("M", "Azul", 4));
                prod(stylehub, "Remera Infantil", "Remera de algodón peinado.",
                        "9000", "https://picsum.photos/seed/sh5/600/700", ninos,
                        v("4", "Rojo", 6), v("6", "Rojo", 6));
                prod(stylehub, "Gorra Clásica", "Gorra ajustable unisex.",
                        "7500", "https://picsum.photos/seed/sh6/600/700", acc,
                        v("Único", "Negro", 20));

                prod(urbana, "Jean Skinny", "Jean elastizado tiro alto.",
                        "21000", "https://picsum.photos/seed/ur1/600/700", mujer,
                        v("S", "Azul", 3), v("M", "Azul", 4));
                prod(urbana, "Campera Bomber", "Campera liviana con cierre.",
                        "32000", "https://picsum.photos/seed/ur2/600/700", hombre,
                        v("L", "Negro", 2), v("XL", "Negro", 2));
                prod(urbana, "Hoodie Oversize", "Hoodie frisa premium.",
                        "27500", "https://picsum.photos/seed/ur3/600/700", hombre,
                        v("M", "Gris", 3), v("L", "Gris", 3));
            }

            // Asigna la tienda demo a productos viejos que hayan quedado sin tienda
            productoRepository.findAll().forEach(p -> {
                if (p.getTienda() == null) {
                    p.setTienda(stylehub);
                    productoRepository.save(p);
                }
            });

            // Asigna la tienda demo a pedidos viejos sin tienda
            pedidoRepository.findAll().forEach(p -> {
                if (p.getTienda() == null) {
                    p.setTienda(stylehub);
                    pedidoRepository.save(p);
                }
            });
        };
    }

    private Usuario crearUsuarioSiFalta(String nombre, String email, String pass, Rol rol) {
        return usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(pass));
            u.setRol(rol);
            return usuarioRepository.save(u);
        });
    }

    private Tienda crearTiendaSiFalta(String slug, String nombre, Usuario dueno,
                                      String descripcion, String whatsapp) {
        return tiendaRepository.findBySlug(slug).orElseGet(() -> {
            Tienda t = new Tienda();
            t.setSlug(slug);
            t.setNombre(nombre);
            t.setDescripcion(descripcion);
            t.setDueno(dueno);
            t.setWhatsapp(whatsapp);
            t.setPlan(Plan.BASICO);
            return tiendaRepository.save(t);
        });
    }

    private Categoria cat(String nombre, String desc) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(desc);
        return categoriaRepository.save(c);
    }

    private Variante v(String talle, String color, int stock) {
        Variante v = new Variante();
        v.setTalle(talle);
        v.setColor(color);
        v.setStock(stock);
        return v;
    }

    private void prod(Tienda tienda, String nombre, String desc, String precio, String img,
                      Categoria cat, Variante... variantes) {
        Producto p = new Producto();
        p.setTienda(tienda);
        p.setNombre(nombre);
        p.setDescripcion(desc);
        p.setPrecio(new BigDecimal(precio));
        p.setImagenUrl(img);
        p.setCategoria(cat);
        for (Variante v : variantes) {
            v.setProducto(p);
            p.getVariantes().add(v);
        }
        productoRepository.save(p);
    }
}