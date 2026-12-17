package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "notificaciones")
public class NotificacionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_not", nullable = false)
    private Integer id;

    @Column(name = "paciente_id")
    private Integer pacienteId;

    @Column(name = "cita_id")
    private Integer citaId;

    @Size(max = 20)
    @Column(name = "tipo", length = 20)
    private String tipo;

    @Column(name = "mensaje", length = Integer.MAX_VALUE)
    private String mensaje;

    @Size(max = 20)
    @Column(name = "estado", length = 20)
    private String estado;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "fecha_envio")
    private Instant fechaEnvio;


}