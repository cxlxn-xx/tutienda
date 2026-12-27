package ar.com.tienda.repository;

import ar.com.tienda.modelo.EstadoSolicitud;
import ar.com.tienda.modelo.SolicitudSuscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudSuscripcionRepository extends JpaRepository<SolicitudSuscripcion, Long> {

    List<SolicitudSuscripcion> findAllByOrderByFechaSolicitudDesc();

    List<SolicitudSuscripcion> findByEstadoOrderByFechaSolicitudDesc(EstadoSolicitud estado);

    List<SolicitudSuscripcion> findByTiendaIdOrderByFechaSolicitudDesc(Long tiendaId);

    Optional<SolicitudSuscripcion> findFirstByTiendaIdAndEstadoOrderByFechaSolicitudDesc(
            Long tiendaId, EstadoSolicitud estado);

    long countByEstado(EstadoSolicitud estado);
}