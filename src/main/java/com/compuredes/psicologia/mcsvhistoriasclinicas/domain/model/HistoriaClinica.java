package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
public class HistoriaClinica {
    private Long idHcl;
    private Integer pacienteId;
    private Integer psicologoId;
    private Integer citaId;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
    private LocalDateTime fecha;
}
