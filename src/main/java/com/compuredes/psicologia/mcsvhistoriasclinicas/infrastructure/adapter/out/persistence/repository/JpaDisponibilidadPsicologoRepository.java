package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.DisponibilidadPsicologoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaDisponibilidadPsicologoRepository
        extends JpaRepository<DisponibilidadPsicologoEntity, Integer> {

    List<DisponibilidadPsicologoEntity> findByPsicologoId(Integer psicologoId);

    List<DisponibilidadPsicologoEntity> findByPsicologoIdAndDiaSemana(Integer psicologoId, Integer diaSemana);
}