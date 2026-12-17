package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.WhatsappPort;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class NotificacionHistoriaService {

    private final PacienteRepositoryPort pacienteRepository;
    private final WhatsappPort whatsappPort;

    public NotificacionHistoriaService(PacienteRepositoryPort pacienteRepository, WhatsappPort whatsappPort) {
        this.pacienteRepository = pacienteRepository;
        this.whatsappPort = whatsappPort;
    }

    public void notificarHistoriaCreada(HistoriaCreadaEvent event) {
        if (event.getPacienteId() == null) return;

        Integer pacienteId = event.getPacienteId();
        Paciente paciente = pacienteRepository.buscarPorId(pacienteId).orElse(null);
        if (paciente == null) return;
        String telefonoDestinatario = paciente.getTelefonoParaNotificacionesWhatsApp();
        if (telefonoDestinatario == null || telefonoDestinatario.isBlank()) return;

        String param1 = paciente.getNombres();                          // {{1}} - nombre paciente
        String param2 = "Historia #" + event.getIdHcl();                // {{2}} - id o fecha
        String param3 = "Diagnóstico: " + event.getDiagnostico();       // {{3}} - diagnóstico breve
        String param4 = "Registrada";                                   // {{4}} - estado texto

        String mensaje = "HISTORIA|" + param1 + "|" + param2 + "|" + param3 + "|" + param4;

        whatsappPort.enviarNotificacionCita(telefonoDestinatario, Collections.singletonList(mensaje));
    }

}