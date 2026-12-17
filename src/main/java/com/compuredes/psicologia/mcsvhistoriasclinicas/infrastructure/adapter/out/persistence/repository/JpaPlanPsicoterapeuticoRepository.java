package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.repository;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResumenDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PlanPsicoterapeuticoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaPlanPsicoterapeuticoRepository extends JpaRepository<PlanPsicoterapeuticoEntity, Long> {
    @Query("""
            select new com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.DocumentoPacienteResumenDTO(
                documento.id,
                paciente.idPa,
                responsable.idResponsable,
                documento.psicologoId,
                documento.creadoEn,
                documento.actualizadoEn
            )
            from PlanPsicoterapeuticoEntity documento
            join documento.paciente paciente
            left join paciente.responsable responsable
            where paciente.idPa = :pacienteId
            order by documento.creadoEn desc
            """)
    List<DocumentoPacienteResumenDTO> findSummaryByPatientId(@Param("pacienteId") Integer pacienteId);
}