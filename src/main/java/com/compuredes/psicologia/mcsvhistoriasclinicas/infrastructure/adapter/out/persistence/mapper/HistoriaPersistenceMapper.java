package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.HistoriaEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PsicologoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoriaPersistenceMapper {

    // Dominio -> Entity
    @Mapping(target = "paciente", source = "pacienteId")
    @Mapping(target = "psicologo", source = "psicologoId")
    HistoriaEntity toEntity(HistoriaClinica domain);

    // Entidad -> Dominio
    @Mapping(target = "pacienteId", source = "paciente.idPa")
    @Mapping(target = "psicologoId", source = "psicologo.idPsi")
    HistoriaClinica toDomain(HistoriaEntity entity);

    // Helpers for ID -> entity ("ghost" entity with only id set)

    default PacienteEntity mapPaciente(Integer id) {
        if (id == null) return null;
        PacienteEntity p = new PacienteEntity();
        p.setIdPa(id);
        return p;
    }

    default PsicologoEntity mapPsicologo(Integer id) {
        if (id == null) return null;
        PsicologoEntity p = new PsicologoEntity();
        p.setIdPsi(id);
        return p;
    }
}