package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Check(
        name = "ck_plan_sesiones_numero_mes",
        constraints = "numero_sesion > 0 AND EXTRACT(DAY FROM mes_programado) = 1"
)
@Table(
        name = "plan_sesiones",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_plan_sesiones_plan_numero",
                columnNames = {"plan_id", "numero_sesion"}
        )
)
public class PlanSesionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "plan_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_plan_sesiones_plan")
    )
    @OnDelete(action = OnDeleteAction.CASCADE)
    private PlanPsicoterapeuticoEntity plan;

    @Column(name = "numero_sesion", nullable = false)
    private Short numeroSesion;

    @Column(name = "mes_programado", nullable = false)
    private LocalDate mesProgramado;

    @Column(name = "titulo", columnDefinition = "TEXT")
    private String titulo;

    @Column(name = "participantes", columnDefinition = "TEXT")
    private String participantes;

    @Column(name = "objetivo", columnDefinition = "TEXT")
    private String objetivo;

    @Column(name = "actividades", columnDefinition = "TEXT")
    private String actividades;

    @Column(name = "indicadores", columnDefinition = "TEXT")
    private String indicadores;
}
