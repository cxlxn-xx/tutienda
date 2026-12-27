package ar.com.tienda.modelo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ItemCarrito {
    private final Variante variante;
    private final int cantidad;

    public Producto getProducto() { return variante.getProducto(); }

    public BigDecimal getSubtotal() {
        return variante.getProducto().getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }
}