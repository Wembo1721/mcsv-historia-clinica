package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
public class CitaResponseDTO {
    private Integer idCit;
    private Integer pacienteId;
    private Integer psicologoId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaCita;
    private String estado;
    private String motivo;
    private String observacion;
    private String creadaPor;
}