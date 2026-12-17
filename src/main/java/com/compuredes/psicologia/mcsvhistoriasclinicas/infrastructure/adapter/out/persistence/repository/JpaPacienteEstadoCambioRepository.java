package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEstadoCambioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaPacienteEstadoCambioRepository
        extends JpaRepository<PacienteEstadoCambioEntity, Long> {
    List<PacienteEstadoCambioEntity> findByPacienteIdOrderByFechaCambioDesc(Integer pacienteId);
}
