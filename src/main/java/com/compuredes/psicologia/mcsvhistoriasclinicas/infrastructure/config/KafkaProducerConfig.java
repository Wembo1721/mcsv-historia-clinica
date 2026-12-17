package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    // ---------- HistoriaCreadaEvent ----------

    @Bean
    public ProducerFactory<String, HistoriaCreadaEvent> historiaCreadaProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<String, HistoriaCreadaEvent> historiaCreadaKafkaTemplate(
            ProducerFactory<String, HistoriaCreadaEvent> producerFactory
    ) {
        return new KafkaTemplate<>(producerFactory);
    }

    // ---------- CitaCreadaEvent ----------

    @Bean
    public ProducerFactory<String, CitaCreadaEvent> citaCreadaProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<String, CitaCreadaEvent> citaCreadaKafkaTemplate(
            ProducerFactory<String, CitaCreadaEvent> producerFactory
    ) {
        return new KafkaTemplate<>(producerFactory);
    }

    // ---------- Método auxiliar genérico ----------

    private <T> ProducerFactory<String, T> createProducerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        // Evita acoplar a otros microservicios con el nombre del paquete Java
        props.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);

        // Garantiza entrega confiable y evita mensajes duplicados en reintentos
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        return new DefaultKafkaProducerFactory<>(props);
    }
}
