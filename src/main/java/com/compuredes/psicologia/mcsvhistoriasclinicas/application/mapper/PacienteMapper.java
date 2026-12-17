package com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.PacienteResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PacienteMapper {

    @Mapping(target = "idPa", ignore = true)
    Paciente toDomain(PacienteRequestDTO dto);
    PacienteResponseDTO toDTO(Paciente domain);
    List<PacienteResponseDTO> toDTOList(List<Paciente> domainList);
}
