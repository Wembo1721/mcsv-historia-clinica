package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.ExpedienteClinico;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.HistoriaClinica;


public interface HistoriaClinicaUseCase extends BaseCrudUseCase<HistoriaClinica, Long> {
    ExpedienteClinico obtenerExpedienteCompleto(Long pacienteId);
}
