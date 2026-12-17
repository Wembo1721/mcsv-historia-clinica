package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;

import java.time.LocalDateTime;
import java.util.List;

public interface CitaUseCase extends BaseCrudUseCase<Cita, Integer> {
    List<Cita> listarPorPsicologoYFechaEntre(Integer psicologoId, LocalDateTime desde, LocalDateTime hasta);

    List<Cita> listarPorPaciente(Integer pacienteId);

    Cita confirmar(Integer id);

    Cita cancelar(Integer id);

    Cita reagendar(Integer id, Cita cambios);

}
