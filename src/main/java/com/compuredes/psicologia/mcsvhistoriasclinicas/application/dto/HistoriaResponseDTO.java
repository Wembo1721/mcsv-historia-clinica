package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class HistoriaResponseDTO {
    private Long idHcl;
    private LocalDateTime fecha;
    private Long pacienteId;
    private Long psicologoId;
    private Long citaId;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
}
