package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.CodigoPais;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "responsables")
public class ResponsableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_responsable", nullable = false)
    private Integer idResponsable;

    @Column(name = "cedula", length = 20)
    private String cedula;

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "apellidos", length = 100)
    private String apellidos;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "codigo_pais", length = 30)
    private CodigoPais codigoPais;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "direccion", length = Integer.MAX_VALUE)
    private String direccion;
}
