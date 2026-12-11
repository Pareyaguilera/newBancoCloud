package com.example.bancocloud_negocio.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Value("${bancocloud.kafka.topics.transferencias}")
    private String topicTransferencias;

    @Value("${bancocloud.kafka.topics.alertas}")
    private String topicAlertas;

    @Value("${bancocloud.kafka.topics.dlt}")
    private String topicDlt;

    @Value("${bancocloud.kafka.topics.streams-alertas}")
    private String topicStreamsAlertas;

    // Tópico 1: Flujo principal de eventos de transferencias (retención 7 días, limpieza delete)
    @Bean
    public NewTopic transferenciasEventosTopic() {
        return TopicBuilder.name(topicTransferencias)
                .partitions(3)
                .replicas(2)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000") // 7 días
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .build();
    }

    // Tópico 2: Alertas de fraude y auditoría (retención 30 días, limpieza compact + delete)
    @Bean
    public NewTopic alertasFraudeTopic() {
        return TopicBuilder.name(topicAlertas)
                .partitions(2)
                .replicas(2)
                .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000") // 30 días
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, "compact,delete")
                .build();
    }

    // Tópico de respaldo (Dead Letter Topic) para mensajes que fallen tras los reintentos
    @Bean
    public NewTopic transferenciasDltTopic() {
        return TopicBuilder.name(topicDlt)
                .partitions(1)
                .replicas(2)
                .config(TopicConfig.RETENTION_MS_CONFIG, "1209600000") // 14 días
                .build();
    }

    // Tópico de salida para la topología de Kafka Streams (transferencias >= $500.000)
    @Bean
    public NewTopic transferenciasAltoValorTopic() {
        return TopicBuilder.name(topicStreamsAlertas)
                .partitions(3)
                .replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000") // 7 días
                .build();
    }

    // Manejo de errores: 2 reintentos con 2 segundos de espera; si persiste el error, envía al DLT
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
        return new DefaultErrorHandler(recoverer, new FixedBackOff(2000L, 2));
    }
}
