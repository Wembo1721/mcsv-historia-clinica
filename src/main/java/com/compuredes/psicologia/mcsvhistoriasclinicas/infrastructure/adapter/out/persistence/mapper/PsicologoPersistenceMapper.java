package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence.entity.PsicologoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PsicologoPersistenceMapper {
    PsicologoEntity toEntity(Psicologo domain);
    Psicologo toDomain(PsicologoEntity entity);
}
