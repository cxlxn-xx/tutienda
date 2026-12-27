package ar.com.tienda.modelo;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class Carrito implements Serializable {
    private final Map<Long, Integer> items = new LinkedHashMap<>();
    public void agregar(Long varianteId, int cantidad) {
        items.merge(varianteId, cantidad, Integer::sum);
    }
    public void actualizar(Long varianteId, int cantidad) {
        if (cantidad <= 0) items.remove(varianteId);
        else items.put(varianteId, cantidad);
    }
    public void eliminar(Long varianteId) { items.remove(varianteId); }
    public void vaciar() { items.clear(); }
    public boolean estaVacio() { return items.isEmpty(); }
    public Map<Long, Integer> getItems() { return items; }

}
