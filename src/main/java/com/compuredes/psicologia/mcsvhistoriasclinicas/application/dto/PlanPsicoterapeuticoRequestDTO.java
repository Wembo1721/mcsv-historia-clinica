package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.time.LocalDate;
import java.util.List;

public record PlanPsicoterapeuticoRequestDTO(
        Integer pacienteId,
        Integer psicologoId,
        LocalDate fechaPrimeraSesion,
        LocalDate fechaHistoriaClinica,
        String motivoConsulta,
        String objetivoPlan,
        String impresionDiagnostica,
        List<PlanSesionRequestDTO> sesiones
) {
}
