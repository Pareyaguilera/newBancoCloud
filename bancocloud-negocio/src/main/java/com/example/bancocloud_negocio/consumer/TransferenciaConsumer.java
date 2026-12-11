package com.example.bancocloud_negocio.consumer;

import com.example.bancocloud_negocio.entity.Transferencia;
import com.example.bancocloud_negocio.repository.TransferenciaRepository;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TransferenciaConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransferenciaConsumer.class);

    private final TransferenciaRepository transferenciaRepository;

    public TransferenciaConsumer(TransferenciaRepository transferenciaRepository) {
        this.transferenciaRepository = transferenciaRepository;
    }

    @RabbitListener(queues = "${bancocloud.rabbitmq.queue.transferencias}")
    public void procesarTransferencia(String mensaje,
                                      Channel channel,
                                      @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.info("[RABBITMQ] Procesando transferencia ID: {}", mensaje);

        try {
            Integer id = Integer.valueOf(mensaje.trim());
            Transferencia tx = transferenciaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("No existe transferencia con ID=" + id));

            // Si ya fue anulada por un administrador, confirmamos sin sobrescribir su estado
            if ("ANULADA".equalsIgnoreCase(tx.getEstado())) {
                log.info("[RABBITMQ] Transferencia ID={} ya está ANULADA. Confirmando ACK.", id);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // Simulación de error para probar la Dead Letter Queue (cuenta origen 999)
            if ("999".equals(tx.getCuentaOrigen())) {
                tx.setEstado("RECHAZADA");
                transferenciaRepository.save(tx);
                throw new RuntimeException("Error simulado de saldo insuficiente");
            }

            // Flujo normal: marcar como COMPLETADA en RDS y confirmar ACK manual
            tx.setEstado("COMPLETADA");
            transferenciaRepository.save(tx);

            channel.basicAck(deliveryTag, false);
            log.info("[RABBITMQ] Transferencia ID={} actualizada a COMPLETADA y confirmada (ACK).", id);

        } catch (Exception e) {
            log.error("[RABBITMQ] Error al procesar transferencia ID={}: {}", mensaje, e.getMessage());
            // requeue = false deriva el mensaje automáticamente a transferencia.dlq
            channel.basicNack(deliveryTag, false, false);
            log.warn("[RABBITMQ] Mensaje ID={} derivado a la Dead Letter Queue (DLQ).", mensaje);
        }
    }

    @RabbitListener(queues = "${bancocloud.rabbitmq.queue.dlq}")
    public void procesarDlq(String mensaje,
                            Channel channel,
                            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) throws IOException {
        log.error("[RABBITMQ DLQ] Mensaje no entregado registrado en logs -> payload='{}'", mensaje);
        channel.basicAck(deliveryTag, false);
    }
}