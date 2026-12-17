package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;

import java.util.List;
import java.util.Optional;

public interface PacienteQueryUseCase {
    Optional<Paciente> buscarPorCedula(String cedula);
    List<Paciente> buscarPorApellidos(String apellidos);
}