package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaCreadaEvent {
    private Integer idHcl;
    private Integer pacienteId;
    private Integer psicologoId;
    private Integer citaId;
    private String diagnostico;
}