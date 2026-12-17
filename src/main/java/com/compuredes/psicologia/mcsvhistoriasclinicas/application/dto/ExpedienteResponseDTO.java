package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ExpedienteResponseDTO {
    private PacienteResponseDTO paciente;
    private List<HistoriaResponseDTO> historialDeSesiones;

    // Constructores, Getters y Setters
    public ExpedienteResponseDTO(PacienteResponseDTO paciente, List<HistoriaResponseDTO> historialDeSesiones) {
        this.paciente = paciente;
        this.historialDeSesiones = historialDeSesiones;
    }
}