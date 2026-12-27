package ar.com.tienda.repository;

import ar.com.tienda.modelo.EstadoPedido;
import ar.com.tienda.modelo.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findAllByOrderByFechaDesc();

    Page<Pedido> findAllByOrderByFechaDesc(Pageable pageable);

    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    Page<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado, Pageable pageable);

    long countByEstado(EstadoPedido estado);
    List<Pedido> findByTiendaIdOrderByFechaDesc(Long tiendaId);

    Page<Pedido> findAllByTiendaIdOrderByFechaDesc(Long tiendaId, Pageable pageable);

    Page<Pedido> findByTiendaIdAndEstadoOrderByFechaDesc(Long tiendaId, EstadoPedido estado, Pageable pageable);

    long countByTiendaIdAndEstado(Long tiendaId, EstadoPedido estado);

    long countByTiendaId(Long tiendaId);
}