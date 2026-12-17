package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in.messaging;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service.NotificacionCitaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CitaCreadaConsumer {

    private static final Logger log = LoggerFactory.getLogger(CitaCreadaConsumer.class);
    private final NotificacionCitaService notificacionCitaService;

    public CitaCreadaConsumer(NotificacionCitaService notificacionCitaService) {
        this.notificacionCitaService = notificacionCitaService;
    }

    @KafkaListener(
        topics = "${app.kafka.topics.cita-agendada}",
        containerFactory = "citaCreadaKafkaListenerContainerFactory")

    public void onCambioCita(CitaCreadaEvent event) {
        log.info("Evento de notificación de cita recibido: id={}, pacienteId={}, psicologoId={}, estado={}",
                event.getIdCit(), event.getPacienteId(), event.getPsicologoId(), event.getEstado());
        notificacionCitaService.notificarCambioCita(event);
    }
}