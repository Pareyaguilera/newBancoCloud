package com.example.bancocloud_negocio.service;

import com.example.bancocloud_negocio.dto.AlertaFraudeDto;
import com.example.bancocloud_negocio.dto.TransferenciaEventoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${bancocloud.kafka.topics.transferencias}")
    private String topicTransferencias;

    @Value("${bancocloud.kafka.topics.alertas}")
    private String topicAlertas;

    public KafkaEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicarEventoTransferencia(TransferenciaEventoDto evento) {
        String key = evento.getTransferenciaId() != null ? evento.getTransferenciaId().toString() : "sin-id";
        kafkaTemplate.send(topicTransferencias, key, evento)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("[KAFKA PRODUCER] Evento enviado a '{}' | key={} | particion={} | offset={}",
                                topicTransferencias, key,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("[KAFKA PRODUCER] Error enviando evento a '{}': {}",
                                topicTransferencias, ex.getMessage());
                    }
                });
    }

    public void publicarAlertaFraude(AlertaFraudeDto alerta) {
        String key = alerta.getTransferenciaId() != null ? alerta.getTransferenciaId().toString() : "alerta";
        kafkaTemplate.send(topicAlertas, key, alerta)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.warn("[KAFKA PRODUCER] Alerta enviada a '{}' | key={} | particion={} | offset={}",
                                topicAlertas, key,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    } else {
                        log.error("[KAFKA PRODUCER] Error enviando alerta a '{}': {}",
                                topicAlertas, ex.getMessage());
                    }
                });
    }
}
