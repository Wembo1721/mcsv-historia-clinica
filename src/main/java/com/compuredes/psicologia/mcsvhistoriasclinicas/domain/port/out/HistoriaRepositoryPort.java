package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;

import java.util.List;

public interface HistoriaRepositoryPort extends BaseRepositoryPort<HistoriaClinica, Long> {
    long contarPorPaciente(Integer pacienteId);
    List<HistoriaClinica> buscarPorPacienteId(Long pacienteId);
}
