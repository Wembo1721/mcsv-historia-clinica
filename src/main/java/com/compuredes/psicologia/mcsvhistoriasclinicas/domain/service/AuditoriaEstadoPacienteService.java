package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.PacienteEstadoCambio;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteEstadoCambioRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaEstadoPacienteService {

    private final PacienteEstadoCambioRepositoryPort auditRepository;

    public AuditoriaEstadoPacienteService(PacienteEstadoCambioRepositoryPort auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void registrarCambio(Integer pacienteId, String estadoAnterior, String estadoNuevo, String origen) {
        if ((estadoAnterior == null && estadoNuevo == null) ||
            (estadoAnterior != null && estadoAnterior.equalsIgnoreCase(estadoNuevo))) {
            return; // no hay cambio real
        }

        PacienteEstadoCambio cambio = new PacienteEstadoCambio();
        cambio.setPacienteId(pacienteId);
        cambio.setEstadoAnterior(estadoAnterior);
        cambio.setEstadoNuevo(estadoNuevo);
        cambio.setFechaCambio(LocalDateTime.now());
        cambio.setOrigen(origen);

        auditRepository.guardar(cambio);
    }

    // 🔹 Nuevo: obtener historial completo de un paciente
    public List<PacienteEstadoCambio> obtenerHistorial(Integer pacienteId) {
        return auditRepository.listarPorPaciente(pacienteId);
    }
}