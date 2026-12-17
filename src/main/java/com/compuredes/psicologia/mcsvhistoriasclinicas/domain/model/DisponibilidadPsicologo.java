package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class DisponibilidadPsicologo {
    private Integer idDps;
    private Integer psicologoId;
    private Integer diaSemana;   // 1..7
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime horaInicio;
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime horaFin;
}