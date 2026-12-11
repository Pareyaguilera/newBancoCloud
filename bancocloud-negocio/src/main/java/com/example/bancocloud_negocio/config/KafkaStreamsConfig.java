package com.example.bancocloud_negocio.config;

import com.example.bancocloud_negocio.dto.AlertaFraudeDto;
import com.example.bancocloud_negocio.dto.TransferenciaEventoDto;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.state.KeyValueStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

import java.time.LocalDateTime;

@Configuration
@EnableKafkaStreams
public class KafkaStreamsConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaStreamsConfig.class);
    private static final double UMBRAL_ALTO_VALOR = 500000.0;

    public static final String STORE_MONTO_POR_CUENTA = "monto-acumulado-por-cuenta";
    public static final String STORE_CONTEO_POR_TIPO = "conteo-por-tipo-evento";

    @Value("${bancocloud.kafka.topics.transferencias}")
    private String topicEntrada;

    @Value("${bancocloud.kafka.topics.streams-alertas}")
    private String topicSalidaAltoValor;

    @Bean
    public KStream<String, TransferenciaEventoDto> transferenciasStreamsTopology(StreamsBuilder builder) {
        JacksonJsonSerde<TransferenciaEventoDto> transferenciaSerde =
                new JacksonJsonSerde<>(TransferenciaEventoDto.class);
        JacksonJsonSerde<AlertaFraudeDto> alertaSerde =
                new JacksonJsonSerde<>(AlertaFraudeDto.class);

        // 1. Lectura continua del tópico principal
        KStream<String, TransferenciaEventoDto> streamEntrada = builder.stream(
                topicEntrada,
                Consumed.with(Serdes.String(), transferenciaSerde)
        );

        // Filtro de seguridad para ignorar payloads inválidos (como los de prueba DLT con monto negativo)
        KStream<String, TransferenciaEventoDto> streamValido = streamEntrada.filter(
                (key, tx) -> tx != null && tx.getMonto() != null && tx.getMonto() > 0
        );

        // 2. RAMA STATELESS: filtrar montos >= $500.000, transformar a AlertaFraudeDto y publicar en nuevo tópico
        streamValido
                .filter((key, tx) -> tx.getMonto() >= UMBRAL_ALTO_VALOR)
                .mapValues(tx -> {
                    log.warn("[KAFKA STREAMS] Alto valor detectado -> ID={} | cuenta={} | monto=${}",
                            tx.getTransferenciaId(), tx.getCuentaOrigen(), tx.getMonto());
                    return new AlertaFraudeDto(
                            tx.getTransferenciaId(),
                            tx.getMonto(),
                            "Detectado en tiempo real por Kafka Streams (>= $500.000)",
                            "ALTO",
                            LocalDateTime.now().toString()
                    );
                })
                .to(topicSalidaAltoValor, Produced.with(Serdes.String(), alertaSerde));

        // 3. RAMA STATEFUL A: monto total acumulado por cuenta de origen (State Store consultable)
        streamValido
                .filter((key, tx) -> tx.getCuentaOrigen() != null && !tx.getCuentaOrigen().isBlank())
                .groupBy(
                        (key, tx) -> tx.getCuentaOrigen(),
                        Grouped.with(Serdes.String(), transferenciaSerde)
                )
                .aggregate(
                        () -> 0.0,
                        (cuenta, tx, acumulado) -> acumulado + tx.getMonto(),
                        Materialized.<String, Double, KeyValueStore<Bytes, byte[]>>as(STORE_MONTO_POR_CUENTA)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(Serdes.Double())
                );

        // 4. RAMA STATEFUL B: conteo total de eventos por tipo (CREADA / ANULADA)
        streamValido
                .filter((key, tx) -> tx.getTipoEvento() != null && !tx.getTipoEvento().isBlank())
                .groupBy(
                        (key, tx) -> tx.getTipoEvento(),
                        Grouped.with(Serdes.String(), transferenciaSerde)
                )
                .count(
                        Materialized.<String, Long, KeyValueStore<Bytes, byte[]>>as(STORE_CONTEO_POR_TIPO)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(Serdes.Long())
                );

        return streamEntrada;
    }
}