package ar.com.tienda.service;

import ar.com.tienda.modelo.Variante;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductoServiceTest {

    @Test
    void parsearVariantes_ok() {
        List<Variante> vs = ProductoService.parsearVariantes("M|Negro|5\nL|Blanco|3");
        assertEquals(2, vs.size());
        assertEquals("M", vs.get(0).getTalle());
        assertEquals("Negro", vs.get(0).getColor());
        assertEquals(5, vs.get(0).getStock());
        assertEquals("L", vs.get(1).getTalle());
    }

    @Test
    void parsearVariantes_ignoraLineasVacias() {
        List<Variante> vs = ProductoService.parsearVariantes("M|Negro|5\n\n  \nL|Blanco|3\n");
        assertEquals(2, vs.size());
    }

    @Test
    void parsearVariantes_formatoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductoService.parsearVariantes("M|Negro"));
    }

    @Test
    void parsearVariantes_stockNoNumerico() {
        assertThrows(IllegalArgumentException.class,
                () -> ProductoService.parsearVariantes("M|Negro|abc"));
    }

    @Test
    void serializarVariantes_ok() {
        Variante v1 = new Variante(); v1.setTalle("M"); v1.setColor("Negro"); v1.setStock(5);
        Variante v2 = new Variante(); v2.setTalle("L"); v2.setColor("Blanco"); v2.setStock(3);
        String s = ProductoService.serializarVariantes(List.of(v1, v2));
        assertEquals("M|Negro|5\nL|Blanco|3", s);
    }
}