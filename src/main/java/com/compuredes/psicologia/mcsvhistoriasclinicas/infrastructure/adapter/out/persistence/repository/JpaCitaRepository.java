package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.CitaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaCitaRepository extends JpaRepository<CitaEntity, Integer> {

    List<CitaEntity> findByPsicologo_IdPsiAndFechaCitaBetween(
            Integer psicologoId,
            LocalDateTime desde,
            LocalDateTime hasta
    );
    // Para recordatorios: citas en cierto estado dentro de un rango de fecha
    List<CitaEntity> findByEstadoAndFechaCitaBetween(
            String estado,
            LocalDateTime desde,
            LocalDateTime hasta
    );
    // 🔹 Todas las citas de un paciente, ordenadas por fecha de cita (más reciente primero)
    List<CitaEntity> findByPaciente_IdPaOrderByFechaCitaDesc(Integer pacienteId);
}