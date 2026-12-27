package ar.com.tienda.modelo;

public enum Plan {
    FREE(10),
    BASICO(50),
    PRO(-1);

    private final int maxProductos;

    Plan(int maxProductos) { this.maxProductos = maxProductos; }

    public int maxProductos() { return maxProductos; }
    public boolean esIlimitado() { return maxProductos < 0; }
}