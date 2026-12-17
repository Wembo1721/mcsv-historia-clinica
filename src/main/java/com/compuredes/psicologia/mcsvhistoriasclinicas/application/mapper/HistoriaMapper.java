package com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.HistoriaRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.HistoriaResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HistoriaMapper {
    @Mapping(target = "idHcl", ignore = true)
    HistoriaClinica toDomain(HistoriaRequestDTO dto);
    HistoriaResponseDTO toDTO(HistoriaClinica domain);
    List<HistoriaResponseDTO> toDTOList(List<HistoriaClinica> domainList);
}
