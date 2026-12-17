package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class Responsable {
    private Integer idResponsable;
    private String cedula;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;
    private CodigoPais codigoPais;
    private String email;
    private String direccion;
}
