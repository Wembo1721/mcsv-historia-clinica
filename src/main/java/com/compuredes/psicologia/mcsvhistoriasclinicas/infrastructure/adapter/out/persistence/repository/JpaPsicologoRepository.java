package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PsicologoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaPsicologoRepository extends JpaRepository<PsicologoEntity, Integer> {
}
