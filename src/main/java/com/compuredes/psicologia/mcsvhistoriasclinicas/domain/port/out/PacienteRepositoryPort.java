package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;

import java.util.List;
import java.util.Optional;

public interface PacienteRepositoryPort extends BaseRepositoryPort<Paciente, Integer> {
    Optional<Paciente> buscarPorCedula(String cedula);
    List<Paciente> buscarPorApellidos(String apellidos);
    List<Paciente> listarEnTratamiento();
}