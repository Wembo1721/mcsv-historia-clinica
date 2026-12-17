package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HistoriaRequestDTO {
    private Long pacienteId;
    private Long psicologoId;
    private Long citaId;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
}
