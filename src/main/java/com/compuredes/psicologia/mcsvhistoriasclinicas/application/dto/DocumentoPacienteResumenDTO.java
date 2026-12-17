package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.time.Instant;

public record DocumentoPacienteResumenDTO(
        Long id,
        Integer pacienteId,
        Integer responsableId,
        Integer psicologoId,
        Instant creadoEn,
        Instant actualizadoEn
) {
}
