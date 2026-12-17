package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.CodigoPais;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "pacientes")
public class PacienteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pa", nullable = false)
    private Integer idPa;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "estado", length = 20)
    private String estado;

    @Column(name = "direccion", length = Integer.MAX_VALUE)
    private String direccion;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "codigo_pais", length = 30, nullable = false, columnDefinition = "VARCHAR(30) DEFAULT 'ECUADOR'")
    private CodigoPais codigoPais = CodigoPais.ECUADOR; // Default para evitar NullPointerException en registros antiguos

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "apellidos", length = 100)
    private String apellidos;

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "cedula", length = 20)
    private String cedula;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "responsable_id")
    private ResponsableEntity responsable;

    @Column(name = "parentesco_responsable", length = 50)
    private String parentescoResponsable;

    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HistoriaEntity> historialClnico = new ArrayList<>();

}