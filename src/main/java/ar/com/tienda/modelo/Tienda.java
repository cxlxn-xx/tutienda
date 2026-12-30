package ar.com.tienda.modelo;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tiendas")
@Getter @Setter @NoArgsConstructor
public class Tienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "banner_url", length = 500)
    private String bannerUrl;

    @Column(length = 30)
    private String whatsapp;

    @Column(length = 100)
    private String instagram;
    @Column(name = "sobre_nosotros", length = 2000)
    private String sobreNosotros;

    @Column(name = "horario_atencion", length = 200)
    private String horarioAtencion;

    @Column(name = "ubicacion", length = 200)
    private String ubicacion;

    @Column(name = "email_contacto", length = 150)
    private String emailContacto;

    @Column(name = "info_pago_envio", length = 1500)
    private String infoPagoEnvio;

    @Column(name = "color_primario", length = 20)
    private String colorPrimario = "#212529";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plan plan = Plan.FREE;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(name = "fecha_alta", nullable = false)
    private LocalDateTime fechaAlta = LocalDateTime.now();

    @Column(name = "vence_plan")
    private LocalDateTime vencePlan;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario dueno;
}