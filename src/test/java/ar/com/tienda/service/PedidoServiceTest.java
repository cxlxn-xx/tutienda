package ar.com.tienda.service;

import ar.com.tienda.modelo.*;
import ar.com.tienda.repository.PedidoRepository;
import ar.com.tienda.repository.VarianteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class   PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock private VarianteRepository varianteRepository;
    @Mock private NotificacionService notificacion;
    @InjectMocks
    private PedidoService pedidoService;

    private Usuario usuario;
    private Producto producto;
    private Variante variante;

    @BeforeEach
    void setup() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Cliente");
        usuario.setEmail("c@x.com");

        producto = new Producto();
        producto.setId(10L);
        producto.setNombre("Camisa");
        producto.setPrecio(new BigDecimal("1000"));

        variante = new Variante();
        variante.setId(100L);
        variante.setProducto(producto);
        variante.setTalle("M");
        variante.setColor("Negro");
        variante.setStock(5);
    }

    @Test
    void crearPendiente_fallaConCarritoVacio() {
        Carrito carrito = new Carrito();
        assertThrows(IllegalStateException.class,
                () -> pedidoService.crearPendiente(usuario, carrito, "Calle 1"));
    }

    @Test
    void crearPendiente_fallaConStockInsuficiente() {
        Carrito carrito = new Carrito();
        carrito.agregar(100L, 10);
        when(varianteRepository.findById(100L)).thenReturn(Optional.of(variante));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> pedidoService.crearPendiente(usuario, carrito, "Calle 1"));
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearPendiente_calculaTotalCorrectamente() {
        Carrito carrito = new Carrito();
        carrito.agregar(100L, 3);
        when(varianteRepository.findById(100L)).thenReturn(Optional.of(variante));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        Pedido pedido = pedidoService.crearPendiente(usuario, carrito, "Calle 1");

        assertEquals(new BigDecimal("3000"), pedido.getTotal());
        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());
        assertEquals(1, pedido.getDetalles().size());
        assertEquals("M", pedido.getDetalles().get(0).getTalle());
        assertEquals("Negro", pedido.getDetalles().get(0).getColor());
    }

    @Test
    void confirmarPago_descuentaStockYConfirmaPedido() {
        DetallePedido d = new DetallePedido();
        d.setProducto(producto);
        d.setTalle("M");
        d.setColor("Negro");
        d.setCantidad(2);
        d.setPrecioUnitario(new BigDecimal("1000"));

        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setUsuario(usuario);
        pedido.setTotal(new BigDecimal("2000"));
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.agregarDetalle(d);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(varianteRepository.findByProductoAndTalleAndColor(10L, "M", "Negro"))
                .thenReturn(Optional.of(variante));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        pedidoService.confirmarPago(1L);

        assertEquals(3, variante.getStock());
        assertEquals(EstadoPedido.CONFIRMADO, pedido.getEstado());
        verify(notificacion).pedidoConfirmado(any(Pedido.class));
    }

    @Test
    void confirmarPago_fallaSiYaEstaConfirmado() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(IllegalStateException.class, () -> pedidoService.confirmarPago(1L));
    }

    @Test
    void cancelar_fallaSiEstaEnviado() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setEstado(EstadoPedido.ENVIADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));

        assertThrows(IllegalStateException.class, () -> pedidoService.cancelar(1L));
    }

    @Test
    void cancelar_confirmadoReponeStock() {
        DetallePedido d = new DetallePedido();
        d.setProducto(producto);
        d.setTalle("M");
        d.setColor("Negro");
        d.setCantidad(2);
        d.setPrecioUnitario(new BigDecimal("1000"));

        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setEstado(EstadoPedido.CONFIRMADO);
        pedido.agregarDetalle(d);

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(varianteRepository.findByProductoAndTalleAndColor(10L, "M", "Negro"))
                .thenReturn(Optional.of(variante));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        pedidoService.cancelar(1L);

        assertEquals(7, variante.getStock()); // 5 + 2
        assertEquals(EstadoPedido.CANCELADO, pedido.getEstado());
    }
}