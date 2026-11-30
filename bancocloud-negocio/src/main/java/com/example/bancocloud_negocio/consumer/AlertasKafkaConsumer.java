package com.example.bancocloud_negocio.consumer;

import com.example.bancocloud_negocio.dto.AlertaFraudeDto;
import com.example.bancocloud_negocio.service.AnaliticaNegocioService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AlertasKafkaConsumer {

    private final AnaliticaNegocioService analiticaService;

    public AlertasKafkaConsumer(AnaliticaNegocioService analiticaService) {
        this.analiticaService = analiticaService;
    }

    // Consumer Group 3: Procesa exclusivamente las alertas del segundo tópico
    @KafkaListener(
            topics = "${bancocloud.kafka.topics.alertas}",
            groupId = "grupo-alertas"
    )
    public void consumirAlertaFraude(AlertaFraudeDto alerta) {
        analiticaService.procesarAlerta(alerta);
    }
}
