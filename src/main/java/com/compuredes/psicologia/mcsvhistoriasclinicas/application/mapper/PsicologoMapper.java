package com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PsicologoRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PsicologoResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PsicologoMapper {

    @Mapping(target = "idPsi", ignore = true)
    Psicologo toDomain(PsicologoRequestDTO dto);

    @Mapping(target = "id", source = "idPsi")
    PsicologoResponseDTO toDTO(Psicologo domain);

    List<PsicologoResponseDTO> toDTOList(List<Psicologo> domainList);
}