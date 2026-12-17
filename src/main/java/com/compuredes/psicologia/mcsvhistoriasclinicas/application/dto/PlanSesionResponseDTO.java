package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.time.LocalDate;

public record PlanSesionResponseDTO(
        Long id,
        Short numeroSesion,
        LocalDate mesProgramado,
        String titulo,
        String participantes,
        String objetivo,
        String actividades,
        String indicadores
) {
}
