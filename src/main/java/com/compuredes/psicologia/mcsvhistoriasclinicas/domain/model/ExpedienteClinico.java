package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class ExpedienteClinico {
    private Paciente paciente;
    private List<HistoriaClinica> historialDeSesiones;

    public ExpedienteClinico(Paciente paciente, List<HistoriaClinica> historialDeSesiones) {
        this.paciente = paciente;
        this.historialDeSesiones = historialDeSesiones;
    }
}

