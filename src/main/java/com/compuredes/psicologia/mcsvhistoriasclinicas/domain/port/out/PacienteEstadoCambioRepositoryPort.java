package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.PacienteEstadoCambio;

import java.util.List;

public interface PacienteEstadoCambioRepositoryPort
        extends BaseRepositoryPort<PacienteEstadoCambio, Long> {
    List<PacienteEstadoCambio> listarPorPaciente(Integer pacienteId);

}