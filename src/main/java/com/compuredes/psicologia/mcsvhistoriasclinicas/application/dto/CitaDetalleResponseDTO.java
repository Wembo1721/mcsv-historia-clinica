package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CitaDetalleResponseDTO {
    private Integer id;
    private Integer pacienteId;
    private Integer psicologoId;
    private LocalDateTime fecha;
    private String estado;
    private String motivo;
    private String observacion;
    private String creadaPor;
    private LocalDateTime fechaCreacion;

    private PacienteResponseDTO paciente;
    private PsicologoResponseDTO psicologo;
}