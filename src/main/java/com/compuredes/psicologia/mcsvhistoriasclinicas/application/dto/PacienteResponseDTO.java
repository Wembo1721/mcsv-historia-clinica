package com.compuredes.psicologia.mcsvhistoriasclinicas.application.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class PacienteResponseDTO {
    private Integer idPa;
    private String cedula;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;
    private String codigoPais;
    private String email;
    private String direccion;
    private String estado;
    private LocalDateTime fechaCreacion;
    private ResponsableResponseDTO responsable;
    private String parentescoResponsable;
}
