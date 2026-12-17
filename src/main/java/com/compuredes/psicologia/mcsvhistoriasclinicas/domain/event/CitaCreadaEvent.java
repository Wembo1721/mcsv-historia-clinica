package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CitaCreadaEvent {
    private Integer idCit;
    private LocalDateTime fechaCita;
    private Integer pacienteId;
    private Integer psicologoId;
    private String estado;
}
