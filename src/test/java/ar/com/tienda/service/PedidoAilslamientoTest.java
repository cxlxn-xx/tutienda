package ar.com.tienda.service;

import ar.com.tienda.modelo.*;
import ar.com.tienda.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PedidoAislamientoTest {

    @Autowired PedidoService pedidoService;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired TiendaRepository tiendaRepository;
    @Autowired ProductoRepository productoRepository;
    @Autowired CategoriaRepository categoriaRepository;
    @Autowired PedidoRepository pedidoRepository;

    @Test
    void pedidoDeUnaTiendaNoSeObtieneDesdeOtra() {
        Usuario u = new Usuario();
        u.setNombre("Test");
        u.setEmail("test-" + System.nanoTime() + "@t.com");
        u.setPassword("x");
        u.setRol(Rol.VENDEDOR);
        usuarioRepository.save(u);

        Tienda t1 = new Tienda();
        t1.setSlug("t1-" + System.nanoTime());
        t1.setNombre("Tienda 1");
        t1.setDueno(u);
        tiendaRepository.save(t1);

        Tienda t2 = new Tienda();
        t2.setSlug("t2-" + System.nanoTime());
        t2.setNombre("Tienda 2");
        t2.setDueno(u);
        tiendaRepository.save(t2);

        Categoria c = new Categoria();
        c.setNombre("Cat");
        categoriaRepository.save(c);

        Producto p = new Producto();
        p.setNombre("Prod");
        p.setPrecio(new BigDecimal("100"));
        p.setCategoria(c);
        p.setTienda(t1);
        productoRepository.save(p);

        Pedido pedido = new Pedido();
        pedido.setUsuario(u);
        pedido.setTienda(t1);
        pedido.setTotal(new BigDecimal("100"));
        pedido.setFecha(LocalDateTime.now());
        pedidoRepository.save(pedido);

        // Se obtiene desde la tienda dueña
        assertNotNull(pedidoService.obtenerDeTienda(t1.getId(), pedido.getId()));

        // Desde otra tienda debe fallar
        assertThrows(IllegalArgumentException.class,
                () -> pedidoService.obtenerDeTienda(t2.getId(), pedido.getId()));
    }
}