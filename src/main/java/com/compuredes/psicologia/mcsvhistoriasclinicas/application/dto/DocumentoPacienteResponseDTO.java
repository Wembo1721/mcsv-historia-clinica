package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.time.Instant;
import java.util.Map;

public record DocumentoPacienteResponseDTO(
        Long id,
        Integer pacienteId,
        Integer responsableId,
        Integer psicologoId,
        Map<String, Object> datos,
        Instant creadoEn,
        Instant actualizadoEn
) {
}