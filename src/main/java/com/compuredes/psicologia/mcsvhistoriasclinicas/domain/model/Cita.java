package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class Cita {
    private Integer idCit;
    private Integer pacienteId;
    private Integer psicologoId;
    private LocalDateTime fechaCita;
    private LocalDateTime fechaCreacion;
    private String estado;
    private String motivo;
    private String observacion;
    private String creadaPor;
}