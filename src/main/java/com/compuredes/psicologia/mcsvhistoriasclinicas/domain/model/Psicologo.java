package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Psicologo {
    private Integer idPsi;
    private String nombres;
    private String apellidos;
    private String especialidad;
    private String telefono;
    private String email;
}