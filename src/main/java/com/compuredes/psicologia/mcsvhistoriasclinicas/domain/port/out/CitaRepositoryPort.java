package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CitaRepositoryPort extends BaseRepositoryPort<Cita, Integer> {

    // Buscar todas las citas en estado PENDIENTE cuyo horario esté en el rango [desde, hasta]
    List<Cita> buscarPendientesEntre(LocalDateTime desde, LocalDateTime hasta);

    List<Cita> buscarPorPsicologoYFechaEntre(Integer psicologoId, LocalDateTime desde, LocalDateTime hasta);

    // 🔹 Historial de citas por paciente (todas las citas de ese paciente)
    List<Cita> buscarPorPaciente(Integer pacienteId);
}