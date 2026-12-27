package ar.com.tienda.service;

import ar.com.tienda.modelo.*;
import ar.com.tienda.repository.SolicitudSuscripcionRepository;
import ar.com.tienda.repository.TiendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SuscripcionService {

    private final SolicitudSuscripcionRepository solicitudRepository;
    private final TiendaRepository tiendaRepository;

    @Transactional
    public SolicitudSuscripcion crear(Long tiendaId, Plan plan, String comprobanteUrl, String comentario) {
        Tienda tienda = tiendaRepository.findById(tiendaId)
                .orElseThrow(() -> new IllegalArgumentException("Tienda inexistente"));
        if (plan == null) throw new IllegalArgumentException("Elegí un plan");
        if (plan == Plan.FREE) throw new IllegalArgumentException("No se solicita el plan Free");

        if (solicitudRepository
                .findFirstByTiendaIdAndEstadoOrderByFechaSolicitudDesc(tiendaId, EstadoSolicitud.PENDIENTE)
                .isPresent()) {
            throw new IllegalStateException("Ya tenés una solicitud pendiente. Esperá la respuesta del admin.");
        }

        SolicitudSuscripcion s = new SolicitudSuscripcion();
        s.setTienda(tienda);
        s.setPlanSolicitado(plan);
        s.setComprobanteUrl(comprobanteUrl);
        s.setComentario(comentario);
        return solicitudRepository.save(s);
    }

    @Transactional
    public SolicitudSuscripcion aprobar(Long id) {
        SolicitudSuscripcion s = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud inexistente"));
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya fue procesada.");
        }
        Tienda t = s.getTienda();
        LocalDateTime base = t.getVencePlan();
        if (base == null || base.isBefore(LocalDateTime.now())) {
            base = LocalDateTime.now();
        }
        t.setPlan(s.getPlanSolicitado());
        t.setVencePlan(base.plusDays(30));
        tiendaRepository.save(t);

        s.setEstado(EstadoSolicitud.APROBADA);
        s.setFechaResolucion(LocalDateTime.now());
        return solicitudRepository.save(s);
    }

    @Transactional
    public SolicitudSuscripcion rechazar(Long id, String motivo) {
        SolicitudSuscripcion s = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud inexistente"));
        if (s.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new IllegalStateException("La solicitud ya fue procesada.");
        }
        s.setEstado(EstadoSolicitud.RECHAZADA);
        s.setFechaResolucion(LocalDateTime.now());
        s.setMotivoRechazo(motivo);
        return solicitudRepository.save(s);
    }

    public List<SolicitudSuscripcion> listarTodas() {
        return solicitudRepository.findAllByOrderByFechaSolicitudDesc();
    }

    public List<SolicitudSuscripcion> listarPorEstado(EstadoSolicitud estado) {
        return solicitudRepository.findByEstadoOrderByFechaSolicitudDesc(estado);
    }

    public List<SolicitudSuscripcion> listarPorTienda(Long tiendaId) {
        return solicitudRepository.findByTiendaIdOrderByFechaSolicitudDesc(tiendaId);
    }

    public SolicitudSuscripcion pendienteDeTienda(Long tiendaId) {
        return solicitudRepository
                .findFirstByTiendaIdAndEstadoOrderByFechaSolicitudDesc(tiendaId, EstadoSolicitud.PENDIENTE)
                .orElse(null);
    }

    public long cantidadPendientes() {
        return solicitudRepository.countByEstado(EstadoSolicitud.PENDIENTE);
    }
}