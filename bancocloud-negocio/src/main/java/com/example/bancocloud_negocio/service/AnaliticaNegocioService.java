package com.example.bancocloud_negocio.service;

import com.example.bancocloud_negocio.dto.AlertaFraudeDto;
import com.example.bancocloud_negocio.dto.TransferenciaEventoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AnaliticaNegocioService {

    private static final Logger log = LoggerFactory.getLogger(AnaliticaNegocioService.class);
    private static final double UMBRAL_FRAUDE = 500000.0;

    private final KafkaEventProducer kafkaEventProducer;

    public AnaliticaNegocioService(KafkaEventProducer kafkaEventProducer) {
        this.kafkaEventProducer = kafkaEventProducer;
    }

    public void analizarTransferencia(TransferenciaEventoDto evento) {
        // Validación de payload: si falla, DefaultErrorHandler reintenta 2 veces y envía al DLT
        if (evento == null || evento.getMonto() == null || evento.getMonto() <= 0) {
            log.error("[ANALITICA] Payload inválido detectado para transferenciaId={}",
                    evento != null ? evento.getTransferenciaId() : "null");
            throw new IllegalArgumentException("El monto del evento debe ser mayor a 0");
        }

        log.info("[ANALITICA] Procesando transferencia ID={} | tipo={} | monto=${}",
                evento.getTransferenciaId(), evento.getTipoEvento(), evento.getMonto());

        // Regla de negocio: montos altos o anulaciones generan un evento en el segundo tópico
        if (evento.getMonto() >= UMBRAL_FRAUDE) {
            AlertaFraudeDto alerta = new AlertaFraudeDto(
                    evento.getTransferenciaId(),
                    evento.getMonto(),
                    "Transferencia supera umbral de monitoreo ($500.000)",
                    "ALTO",
                    LocalDateTime.now().toString()
            );
            kafkaEventProducer.publicarAlertaFraude(alerta);
        } else if ("ANULADA".equalsIgnoreCase(evento.getTipoEvento())) {
            AlertaFraudeDto alerta = new AlertaFraudeDto(
                    evento.getTransferenciaId(),
                    evento.getMonto(),
                    "Anulación de transferencia registrada",
                    "MEDIO",
                    LocalDateTime.now().toString()
            );
            kafkaEventProducer.publicarAlertaFraude(alerta);
        }
    }

    public void registrarAuditoria(TransferenciaEventoDto evento) {
        log.info("[AUDITORIA] Registro inmutable -> ID={} | origen={} -> destino={} | monto=${} | estado={}",
                evento.getTransferenciaId(), evento.getCuentaOrigen(),
                evento.getCuentaDestino(), evento.getMonto(), evento.getTipoEvento());
    }

    public void procesarAlerta(AlertaFraudeDto alerta) {
        log.warn("[ALERTAS FRAUDE] Riesgo {} | Transferencia ID={} | Monto=${} | Motivo: {}",
                alerta.getNivelRiesgo(), alerta.getTransferenciaId(),
                alerta.getMonto(), alerta.getMotivo());
    }
}
