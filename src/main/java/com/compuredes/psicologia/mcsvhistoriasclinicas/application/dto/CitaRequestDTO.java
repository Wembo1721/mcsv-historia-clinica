package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CitaRequestDTO {
    private Integer pacienteId;
    private Integer psicologoId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaCita;
    private String estado;
    private String motivo;
    private String observacion;
    private String creadaPor;
}