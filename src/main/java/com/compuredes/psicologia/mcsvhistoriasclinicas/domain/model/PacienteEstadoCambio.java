package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class PacienteEstadoCambio {

    private Long id;
    private Integer pacienteId;
    private String estadoAnterior;
    private String estadoNuevo;
    private LocalDateTime fechaCambio;
    private String origen;
}