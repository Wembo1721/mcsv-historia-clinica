package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.CitaEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PsicologoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CitaPersistenceMapper {

    // Dominio -> Entidad
    @Mapping(target = "paciente", source = "pacienteId")
    @Mapping(target = "psicologo", source = "psicologoId")
    CitaEntity toEntity(Cita domain);

    // Entidad -> Dominio
    @Mapping(target = "pacienteId", source = "paciente.idPa")
    @Mapping(target = "psicologoId", source = "psicologo.idPsi")
    Cita toDomain(CitaEntity entity);

    // Helpers para mapear IDs a entidades "fantasma" (solo con id)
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