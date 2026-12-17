package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import java.util.Map;

public record DocumentoPacienteRequestDTO(
        Integer pacienteId,
        Integer psicologoId,
        Map<String, Object> datos
) {
}