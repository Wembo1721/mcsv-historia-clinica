package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service.BaseCrudService;

import java.util.List;

public interface PacienteUseCase extends BaseCrudUseCase<Paciente, Integer>, PacienteQueryUseCase {
    Paciente cambiarEstadoPorId(Integer id, String nuevoEstado, String origenAuditoria);
    Paciente cambiarEstadoPorCedula(String cedula, String nuevoEstado, String origenAuditoria);
    List<Paciente> listarEnTratamiento();
}
