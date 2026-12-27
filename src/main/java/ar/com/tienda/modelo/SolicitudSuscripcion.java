package ar.com.tienda.modelo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_suscripcion")
@Getter @Setter @NoArgsConstructor
public class SolicitudSuscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tienda_id", nullable = false)
    private Tienda tienda;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_solicitado", nullable = false)
    private Plan planSolicitado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @Column(name = "comprobante_url", length = 500)
    private String comprobanteUrl;

    @Column(length = 500)
    private String comentario;

    @Column(name = "motivo_rechazo", length = 500)
    private String motivoRechazo;
}