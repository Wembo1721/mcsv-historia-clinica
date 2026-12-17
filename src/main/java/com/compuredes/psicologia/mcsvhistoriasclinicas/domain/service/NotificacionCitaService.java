package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PsicologoRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.WhatsappPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificacionCitaService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionCitaService.class);
    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final PacienteRepositoryPort pacienteRepository;
    private final PsicologoRepositoryPort psicologoRepository;
    private final WhatsappPort whatsappPort;

    public NotificacionCitaService(
            PacienteRepositoryPort pacienteRepository,
            PsicologoRepositoryPort psicologoRepository,
            WhatsappPort whatsappPort) {
        this.pacienteRepository = pacienteRepository;
        this.psicologoRepository = psicologoRepository;
        this.whatsappPort = whatsappPort;
    }

    public void notificarCambioCita(CitaCreadaEvent event) {
        if (event == null || event.getPacienteId() == null) {
            return;
        }

        Paciente paciente = pacienteRepository.buscarPorId(event.getPacienteId()).orElse(null);
        if (paciente == null) {
            log.warn("No se encontró el paciente con ID {} para notificar cita", event.getPacienteId());
            return;
        }

        String telefonoDestinatario = paciente.getTelefonoParaNotificacionesWhatsApp();
        if (telefonoDestinatario == null || telefonoDestinatario.isBlank()) {
            log.warn("El paciente con ID {} no tiene teléfono válido para WhatsApp", paciente.getIdPa());
            return;
        }

        log.debug("[WHATSAPP CITA] ID Paciente: {}, Teléfono formateado: '{}'",
                paciente.getIdPa(), telefonoDestinatario);

        String nombrePsicologo = "Psicólogo asignado";
        if (event.getPsicologoId() != null) {
            Psicologo psicologo = psicologoRepository.buscarPorId(event.getPsicologoId()).orElse(null);
            if (psicologo != null) {
                nombrePsicologo = psicologo.getNombres() + " " + psicologo.getApellidos();
            }
        }

        // Valores por defecto seguros porque List.of(...) no admite elementos null
        String param1 = paciente.getNombres() != null ? paciente.getNombres() : "Paciente";
        String param2 = event.getFechaCita() != null
                ? event.getFechaCita().format(FECHA_FORMATTER)
                : "Por confirmar";
        String param3 = event.getFechaCita() != null
                ? event.getFechaCita().format(HORA_FORMATTER)
                : "Por confirmar";
        String estado = event.getEstado() != null ? event.getEstado() : "Por confirmar";
        String param4 = nombrePsicologo + ". Estado: " + estado;

        log.info("Enviando notificación WhatsApp de cita al paciente ID {}", paciente.getIdPa());
        whatsappPort.enviarNotificacionCita(
                telefonoDestinatario,
                List.of(param1, param2, param3, param4)
        );
    }
}
