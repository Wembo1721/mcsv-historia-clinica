package com.compuredes.psicologia.mcsvhistoriasclinicas.application.mapper;

import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.CitaRequestDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto.CitaResponseDTO;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CitaMapper {

    // Request DTO -> Dominio
    @Mapping(target = "idCit", ignore = true) // Ignorar el ID generado por la base de datos
    Cita toDomain(CitaRequestDTO dto);
    // Dominio -> Response DTO
    CitaResponseDTO toDTO(Cita domain);
    List<CitaResponseDTO> toDTOList(List<Cita> domainList);
}