package com.example.bancocloud_negocio.consumer;

import com.example.bancocloud_negocio.dto.TransferenciaEventoDto;
import com.example.bancocloud_negocio.service.AnaliticaNegocioService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransferenciaKafkaConsumer {

    private final AnaliticaNegocioService analiticaService;

    public TransferenciaKafkaConsumer(AnaliticaNegocioService analiticaService) {
        this.analiticaService = analiticaService;
    }

    // Consumer Group 1: Balanceo de carga (3 consumidores para las 3 particiones del tópico)
    @KafkaListener(
            topics = "${bancocloud.kafka.topics.transferencias}",
            groupId = "grupo-analitica",
            concurrency = "3"
    )
    public void consumirParaAnalitica(TransferenciaEventoDto evento) {
        analiticaService.analizarTransferencia(evento);
    }

    // Consumer Group 2: Recibe su propia copia del stream para auditoría independiente
    @KafkaListener(
            topics = "${bancocloud.kafka.topics.transferencias}",
            groupId = "grupo-auditoria"
    )
    public void consumirParaAuditoria(TransferenciaEventoDto evento) {
        analiticaService.registrarAuditoria(evento);
    }
}