package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Cita;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Psicologo;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.CitaRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PsicologoRepositoryPort;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.WhatsappPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RecordatorioCitaService {

    private final CitaRepositoryPort citaRepository;
    private final WhatsappPort whatsappPort;
    private final PacienteRepositoryPort pacienteRepository;
    private final PsicologoRepositoryPort psicologoRepository;

    public RecordatorioCitaService(
            CitaRepositoryPort citaRepository,
            WhatsappPort whatsappPort,
            PacienteRepositoryPort pacienteRepository,
            PsicologoRepositoryPort psicologoRepository
    ) {
        this.citaRepository = citaRepository;
        this.whatsappPort = whatsappPort;
        this.pacienteRepository = pacienteRepository;
        this.psicologoRepository = psicologoRepository;
    }

    // Cada hora: 0 segundos, 0 minutos, cada hora, todos los días
    @Scheduled(cron = "0 0 * * * *")
    public void enviarRecordatorios() {
        LocalDateTime ahora = LocalDateTime.now();

        // Ventana: citas que ocurren dentro de ~24h desde ahora, con margen de 30 minutos
        LocalDateTime desde = ahora.plusHours(24);
        LocalDateTime hasta = desde.plusMinutes(30);

        List<Cita> citas = citaRepository.buscarPendientesEntre(desde, hasta);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Cita cita : citas) {
            // 1. Obtener paciente
            if (cita.getPacienteId() == null) {
                continue;
            }

            Paciente paciente = pacienteRepository.buscarPorId(cita.getPacienteId()).orElse(null);
            if (paciente == null) {
                continue;
            }
            String telefonoDestinatario = paciente.getTelefonoParaNotificacionesWhatsApp();
            if (telefonoDestinatario == null || telefonoDestinatario.isBlank()) {
                continue;
            }

            // 2. Obtener psicólogo (opcional)
            String nombrePsicologo = "Psicólogo asignado";
            if (cita.getPsicologoId() != null) {
                Psicologo psicologo = psicologoRepository.buscarPorId(cita.getPsicologoId()).orElse(null);
                if (psicologo != null) {
                    nombrePsicologo = psicologo.getNombres() + " " + psicologo.getApellidos();
                }
            }

            // 3. Construir parámetros para la plantilla de WhatsApp
            String param1 = paciente.getNombres();
            String param2 = cita.getFechaCita().format(formatter);
            String param3 = nombrePsicologo;
            String param4 = "Recordatorio"; // En lugar de "PENDIENTE" o similar

            // IMPORTANTE: Prefijo "CITA|" para que el adaptador use la plantilla de cita
            String mensaje = "CITA|" + param1 + "|" + param2 + "|" + param3 + "|" + param4;

            // 4. Enviar mensaje por WhatsApp
            whatsappPort.enviar(telefonoDestinatario, mensaje);
        }
    }
}