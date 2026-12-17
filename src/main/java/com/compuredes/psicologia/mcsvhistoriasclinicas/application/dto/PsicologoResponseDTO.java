package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PsicologoResponseDTO {
    private Integer id;
    private String nombres;
    private String apellidos;
    private String especialidad;
    private String telefono;
    private String email;
}