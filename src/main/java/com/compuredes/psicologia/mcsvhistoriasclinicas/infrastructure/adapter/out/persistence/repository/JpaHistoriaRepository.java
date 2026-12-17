package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.HistoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaHistoriaRepository extends JpaRepository<HistoriaEntity, Long> {
    long countByPaciente_IdPa(Integer pacienteId);
    List<HistoriaEntity> findByPaciente_IdPaOrderByFechaDesc(Long pacienteId);}