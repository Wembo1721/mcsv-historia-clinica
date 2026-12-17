package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PlanPsicoterapeuticoResponseDTO(
        Long id,
        Integer pacienteId,
        Integer psicologoId,
        LocalDate fechaPrimeraSesion,
        LocalDate fechaHistoriaClinica,
        String motivoConsulta,
        String objetivoPlan,
        String impresionDiagnostica,
        Instant creadoEn,
        Instant actualizadoEn,
        List<PlanSesionResponseDTO> sesiones
) {
}
