package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.config;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    // -------- HistoriaCreadaEvent --------

    @Bean
    public ConsumerFactory<String, HistoriaCreadaEvent> historiaConsumerFactory() {
        return createConsumerFactory(HistoriaCreadaEvent.class);
    }

    @Bean(name = "historiaKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, HistoriaCreadaEvent> historiaKafkaListenerContainerFactory(
            ConsumerFactory<String, HistoriaCreadaEvent> historiaConsumerFactory
    ) {
        return createContainerFactory(historiaConsumerFactory);
    }

    // -------- CitaCreadaEvent --------

    @Bean
    public ConsumerFactory<String, CitaCreadaEvent> citaCreadaConsumerFactory() {
        return createConsumerFactory(CitaCreadaEvent.class);
    }

    @Bean(name = "citaCreadaKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<String, CitaCreadaEvent> citaCreadaKafkaListenerContainerFactory(
            ConsumerFactory<String, CitaCreadaEvent> citaCreadaConsumerFactory
    ) {
        return createContainerFactory(citaCreadaConsumerFactory);
    }

    // -------- Métodos auxiliares genéricos --------

    private <T> ConsumerFactory<String, T> createConsumerFactory(Class<T> eventType) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        // Cambiado a "earliest" para no perder eventos si el consumidor estuvo caído
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonDeserializer<T> jsonDeserializer = new JsonDeserializer<>(eventType, false);
        jsonDeserializer.addTrustedPackages("com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event");

        // Evita que un mensaje corrupto bloquee toda la cola
        ErrorHandlingDeserializer<T> errorHandlingDeserializer = new ErrorHandlingDeserializer<>(jsonDeserializer);

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                errorHandlingDeserializer
        );
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> createContainerFactory(
            ConsumerFactory<String, T> consumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, T> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        // Reintenta 3 veces con espera de 5 segundos si falla la red o Meta responde 5xx
        FixedBackOff backOff = new FixedBackOff(5000L, 3L);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler((record, ex) -> {
            // Aquí puedes registrar en BD o log crítico que la notificación falló definitivamente
            org.slf4j.LoggerFactory.getLogger(KafkaConsumerConfig.class)
                    .error("Notificación descartada tras reintentos. Topic={}, Key={}, Error={}",
                            record.topic(), record.key(), ex.getMessage());
        }, backOff);

        // Si los datos son inválidos (ej. teléfono vacío o plantilla desconocida), no reintentar
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        return errorHandler;
    }

    // Y dentro de tu método createContainerFactory:
    private <T> ConcurrentKafkaListenerContainerFactory<String, T> createContainerFactory(
            ConsumerFactory<String, T> consumerFactory,
            DefaultErrorHandler errorHandler
    ) {
        ConcurrentKafkaListenerContainerFactory<String, T> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }
}
