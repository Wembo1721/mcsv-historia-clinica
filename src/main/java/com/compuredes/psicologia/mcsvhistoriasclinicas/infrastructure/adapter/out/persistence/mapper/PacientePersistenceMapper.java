package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PacienteEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PacientePersistenceMapper {
    PacienteEntity toEntity(Paciente domain);
    Paciente toDomain(PacienteEntity entity);
}
