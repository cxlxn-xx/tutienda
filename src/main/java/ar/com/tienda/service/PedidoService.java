package ar.com.tienda.service;

import ar.com.tienda.datos.DatosEnvio;
import ar.com.tienda.modelo.*;
import ar.com.tienda.repository.PedidoRepository;
import ar.com.tienda.repository.VarianteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final VarianteRepository varianteRepository;
    private final NotificacionService notificacion;

    // ---------- Crear pedido (con Tienda, con DatosEnvio, y versión simple) ----------

    @Transactional
    public Pedido crearPendiente(Usuario usuario, Carrito carrito, DatosEnvio datos, Tienda tienda) {
        if (carrito.estaVacio()) {
            throw new IllegalStateException("El carrito está vacío.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setTienda(tienda);
        pedido.setDireccionEnvio(datos.getDireccionEnvio());
        pedido.setNombreCompleto(datos.getNombreCompleto());
        pedido.setTelefono(datos.getTelefono());
        pedido.setEmailContacto(datos.getEmailContacto());
        pedido.setProvincia(datos.getProvincia());
        pedido.setCiudad(datos.getCiudad());
        pedido.setCodigoPostal(datos.getCodigoPostal());
        pedido.setNotasEnvio(datos.getNotasEnvio());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        BigDecimal total = BigDecimal.ZERO;
        for (var entry : carrito.getItems().entrySet()) {
            Variante variante = varianteRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalStateException("Variante inexistente"));
            int cantidad = entry.getValue();
            if (variante.getStock() < cantidad) {
                throw new IllegalStateException(
                        "Stock insuficiente de \"" + variante.getProducto().getNombre()
                                + "\" (" + variante.getTalle() + " - " + variante.getColor()
                                + "). Disponible: " + variante.getStock());
            }
            DetallePedido d = new DetallePedido();
            d.setProducto(variante.getProducto());
            d.setTalle(variante.getTalle());
            d.setColor(variante.getColor());
            d.setCantidad(cantidad);
            d.setPrecioUnitario(variante.getProducto().getPrecio());
            pedido.agregarDetalle(d);
            total = total.add(d.getSubtotal());
        }
        pedido.setTotal(total);
        Pedido saved = pedidoRepository.save(pedido);
        notificacion.nuevoPedido(saved);
        return saved;
    }

    @Transactional
    public Pedido crearPendiente(Usuario usuario, Carrito carrito, DatosEnvio datos) {
        return crearPendiente(usuario, carrito, datos, null);
    }

    @Transactional
    public Pedido crearPendiente(Usuario usuario, Carrito carrito, String direccionEnvio) {
        DatosEnvio datos = new DatosEnvio();
        datos.setDireccionEnvio(direccionEnvio);
        datos.setNombreCompleto(usuario.getNombre());
        datos.setEmailContacto(usuario.getEmail());
        return crearPendiente(usuario, carrito, datos, null);
    }

    // ---------- Pago / estado ----------

    @Transactional
    public Pedido confirmarPago(Long pedidoId) {
        Pedido pedido = obtener(pedidoId);
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("El pedido ya fue procesado.");
        }
        for (DetallePedido d : pedido.getDetalles()) {
            Variante v = varianteRepository
                    .findByProductoAndTalleAndColor(d.getProducto().getId(), d.getTalle(), d.getColor())
                    .orElseThrow(() -> new IllegalStateException(
                            "La variante " + d.getTalle() + " - " + d.getColor()
                                    + " ya no está disponible"));
            if (v.getStock() < d.getCantidad()) {
                throw new IllegalStateException(
                        "Stock insuficiente para \"" + d.getProducto().getNombre()
                                + "\" (" + d.getTalle() + " - " + d.getColor() + ").");
            }
            v.setStock(v.getStock() - d.getCantidad());
        }
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        Pedido saved = pedidoRepository.save(pedido);
        notificacion.pedidoConfirmado(saved);
        return saved;
    }

    @Transactional
    public Pedido cambiarEstado(Long pedidoId, EstadoPedido nuevoEstado) {
        Pedido pedido = obtener(pedidoId);
        EstadoPedido actual = pedido.getEstado();

        if (actual == nuevoEstado) return pedido;
        if (actual == EstadoPedido.ENVIADO || actual == EstadoPedido.CANCELADO) {
            throw new IllegalStateException("El pedido ya está en estado final (" + actual + ").");
        }
        if (nuevoEstado == EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("No se puede volver a PENDIENTE.");
        }
        if (nuevoEstado == EstadoPedido.CANCELADO && actual == EstadoPedido.CONFIRMADO) {
            reponerStock(pedido);
        }
        pedido.setEstado(nuevoEstado);
        Pedido saved = pedidoRepository.save(pedido);

        if (nuevoEstado == EstadoPedido.ENVIADO)   notificacion.pedidoEnviado(saved);
        if (nuevoEstado == EstadoPedido.CANCELADO) notificacion.pedidoCancelado(saved);

        return saved;
    }

    private void reponerStock(Pedido pedido) {
        for (DetallePedido d : pedido.getDetalles()) {
            varianteRepository
                    .findByProductoAndTalleAndColor(d.getProducto().getId(), d.getTalle(), d.getColor())
                    .ifPresent(v -> v.setStock(v.getStock() + d.getCantidad()));
        }
    }

    @Transactional
    public Pedido cancelar(Long pedidoId) {
        return cambiarEstado(pedidoId, EstadoPedido.CANCELADO);
    }

    // ---------- Consultas globales ----------

    public Pedido obtener(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido inexistente: " + id));
    }

    public List<Pedido> listarTodos() { return pedidoRepository.findAllByOrderByFechaDesc(); }

    public List<Pedido> porUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
    }

    public long countPendientes()  { return pedidoRepository.countByEstado(EstadoPedido.PENDIENTE); }
    public long countConfirmados() { return pedidoRepository.countByEstado(EstadoPedido.CONFIRMADO); }

    public BigDecimal calcularIngresos() {
        return pedidoRepository.findAll().stream()
                .filter(p -> p.getEstado() == EstadoPedido.CONFIRMADO
                        || p.getEstado() == EstadoPedido.ENVIADO)
                .map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Page<Pedido> porEstadoPaginado(EstadoPedido estado, Pageable pageable) {
        if (estado == null) return pedidoRepository.findAllByOrderByFechaDesc(pageable);
        return pedidoRepository.findByEstadoOrderByFechaDesc(estado, pageable);
    }

    // ---------- Consultas por tienda (panel del vendedor) ----------

    public List<Pedido> listarPorTienda(Long tiendaId) {
        return pedidoRepository.findByTiendaIdOrderByFechaDesc(tiendaId);
    }

    public long countPendientesDeTienda(Long tiendaId) {
        return pedidoRepository.countByTiendaIdAndEstado(tiendaId, EstadoPedido.PENDIENTE);
    }

    public long countConfirmadosDeTienda(Long tiendaId) {
        return pedidoRepository.countByTiendaIdAndEstado(tiendaId, EstadoPedido.CONFIRMADO);
    }

    public Page<Pedido> porEstadoPaginadoDeTienda(Long tiendaId, EstadoPedido estado, Pageable pageable) {
        if (estado == null) return pedidoRepository.findAllByTiendaIdOrderByFechaDesc(tiendaId, pageable);
        return pedidoRepository.findByTiendaIdAndEstadoOrderByFechaDesc(tiendaId, estado, pageable);
    }

    public BigDecimal calcularIngresosDeTienda(Long tiendaId) {
        return pedidoRepository.findByTiendaIdOrderByFechaDesc(tiendaId).stream()
                .filter(p -> p.getEstado() == EstadoPedido.CONFIRMADO
                        || p.getEstado() == EstadoPedido.ENVIADO)
                .map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Pedido obtenerDeTienda(Long tiendaId, Long pedidoId) {
        Pedido p = obtener(pedidoId);
        if (p.getTienda() == null || !p.getTienda().getId().equals(tiendaId)) {
            throw new IllegalArgumentException("Pedido inexistente en esta tienda: " + pedidoId);
        }
        return p;
    }
}