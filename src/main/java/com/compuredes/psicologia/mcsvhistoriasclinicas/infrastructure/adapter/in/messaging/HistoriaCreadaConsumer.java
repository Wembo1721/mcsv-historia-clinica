package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.in.messaging;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service.NotificacionHistoriaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
public class HistoriaCreadaConsumer {

    private static final Logger log = LoggerFactory.getLogger(HistoriaCreadaConsumer.class);
    private final NotificacionHistoriaService notificacionHistoriaService;

    public HistoriaCreadaConsumer(NotificacionHistoriaService notificacionHistoriaService) {
        this.notificacionHistoriaService = notificacionHistoriaService;
    }

    @KafkaListener(topics = "${app.kafka.topics.historia-creada}",
    containerFactory = "historiaKafkaListenerContainerFactory")

    public void onHistoriaCreada(HistoriaCreadaEvent event) {
        log.info("Mensaje recibido en historia-creada-topic. HistoriaCreadaEvent: id={}, pacienteId={}, psicologoId={}",
                event.getIdHcl(), event.getPacienteId(), event.getPsicologoId());
        notificacionHistoriaService.notificarHistoriaCreada(event);
    }
}