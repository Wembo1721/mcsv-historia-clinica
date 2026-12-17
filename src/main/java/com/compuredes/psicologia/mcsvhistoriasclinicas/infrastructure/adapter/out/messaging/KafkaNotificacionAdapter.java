package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.messaging;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.NotificacionEventPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaNotificacionAdapter implements NotificacionEventPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaNotificacionAdapter.class);

    private final KafkaTemplate<String, HistoriaCreadaEvent> kafkaTemplateHistoria;
    private final KafkaTemplate<String, CitaCreadaEvent> kafkaTemplateCita;
    private final String historiaCreadaTopic;
    private final String citaAgendadaTopic;

    public KafkaNotificacionAdapter(
            KafkaTemplate<String, HistoriaCreadaEvent> kafkaTemplateHistoria,
            KafkaTemplate<String, CitaCreadaEvent> kafkaTemplateCita,
            @Value("${app.kafka.topics.historia-creada}") String historiaCreadaTopic,
            @Value("${app.kafka.topics.cita-agendada:cita-agendada-topic}") String citaAgendadaTopic
    ) {
        this.kafkaTemplateHistoria = kafkaTemplateHistoria;
        this.kafkaTemplateCita = kafkaTemplateCita;
        this.historiaCreadaTopic = historiaCreadaTopic;
        this.citaAgendadaTopic = citaAgendadaTopic;
    }

    @Override
    public void publicarHistoriaCreada(HistoriaCreadaEvent event) {
        String key = event.getIdHcl() != null ? String.valueOf(event.getIdHcl()) : null;
        kafkaTemplateHistoria.send(historiaCreadaTopic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Error publicando HistoriaCreadaEvent [idHcl={}] en tópico {}", key, historiaCreadaTopic, ex);
                    } else {
                        log.debug("HistoriaCreadaEvent [idHcl={}] enviado a partición {} offset {}",
                                key, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
                });
    }

    @Override
    public void publicarCitaCreada(CitaCreadaEvent event) {
        String key = event.getIdCit() != null ? String.valueOf(event.getIdCit()) : null;
        kafkaTemplateCita.send(citaAgendadaTopic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Error publicando CitaCreadaEvent [idCit={}] en tópico {}", key, citaAgendadaTopic, ex);
                    } else {
                        log.debug("CitaCreadaEvent [idCit={}] enviado a partición {} offset {}",
                                key, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
                });
    }
}
