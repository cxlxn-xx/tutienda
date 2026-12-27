package ar.com.tienda.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;

    private String descripcion;

    private BigDecimal precio;
    private String imagenUrl;
    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Variante> variantes = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tienda_id")
    private Tienda tienda;

    public Tienda getTienda() { return tienda; }
    public void setTienda(Tienda tienda) { this.tienda = tienda; }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public List<Variante> getVariantes() {
        return variantes;
    }

    public void setVariantes(List<Variante> variantes) {
        this.variantes = variantes;
    }

    // --- Métodos usados por las plantillas Thymeleaf ---

    public int getStockTotal() {
        if (getVariantes() == null) return 0;
        return getVariantes().stream()
                .filter(v -> v != null && v.getStock() != null)
                .mapToInt(Variante::getStock)
                .sum();
    }

    public boolean isDisponible() {
        return getStockTotal() > 0;
    }

    public List<Variante> getVariantesConStock() {
        if (getVariantes() == null) return List.of();
        return getVariantes().stream()
                .filter(v -> v != null && v.getStock() != null && v.getStock() > 0)
                .toList();
    }

    public List<String> getTallesDisponibles() {
        if (getVariantes() == null) return List.of();
        return getVariantes().stream()
                .filter(v -> v != null && v.getTalle() != null)
                .map(Variante::getTalle)
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> getColoresDisponibles() {
        if (getVariantes() == null) return List.of();
        return getVariantes().stream()
                .filter(v -> v != null && v.getColor() != null)
                .map(Variante::getColor)
                .distinct()
                .sorted()
                .toList();
    }
}