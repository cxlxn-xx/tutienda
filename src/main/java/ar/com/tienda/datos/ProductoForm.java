package ar.com.tienda.datos;

import java.math.BigDecimal;

public class ProductoForm {
    private Long id;
    private String nombre;

    private String descripcion;

    private BigDecimal precio;

    private String imagenUrl;


    private Long categoriaId;


    private String variantesTexto;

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

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getVariantesTexto() {
        return variantesTexto;
    }

    public void setVariantesTexto(String variantesTexto) {
        this.variantesTexto = variantesTexto;
    }
}
