package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaPacienteRepository extends JpaRepository<PacienteEntity, Integer> {

    Optional<PacienteEntity> findByCedula(String cedula);
    List<PacienteEntity> findByApellidosContainingIgnoreCase(String apellidos);
    List<PacienteEntity> findByEstadoIgnoreCase(String estado);
}
