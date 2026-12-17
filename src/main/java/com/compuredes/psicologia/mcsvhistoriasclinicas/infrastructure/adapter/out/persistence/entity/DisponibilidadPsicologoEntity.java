package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "disponibilidad_psicologo")
public class DisponibilidadPsicologoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dps", nullable = false)
    private Integer idDps;

    @Column(name = "psicologo_id")
    private Integer psicologoId;

    @Column(name = "dia_semana")
    private Integer diaSemana;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fin")
    private LocalTime horaFin;


}