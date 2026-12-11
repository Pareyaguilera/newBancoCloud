package com.example.bancocloud_negocio.service;

import com.example.bancocloud_negocio.config.KafkaStreamsConfig;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class KafkaStreamsQueryService {

    private final StreamsBuilderFactoryBean factoryBean;

    public KafkaStreamsQueryService(StreamsBuilderFactoryBean factoryBean) {
        this.factoryBean = factoryBean;
    }

    public Map<String, Object> obtenerMetricasTiempoReal() {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        KafkaStreams streams = factoryBean.getKafkaStreams();

        if (streams == null || streams.state() != KafkaStreams.State.RUNNING) {
            respuesta.put("estado", streams != null ? streams.state().name() : "NO_INICIADO");
            respuesta.put("montoPorCuenta", Map.of());
            respuesta.put("conteoPorTipo", Map.of());
            return respuesta;
        }

        respuesta.put("estado", streams.state().name());
        respuesta.put("montoPorCuenta", leerStore(streams, KafkaStreamsConfig.STORE_MONTO_POR_CUENTA));
        respuesta.put("conteoPorTipo", leerStore(streams, KafkaStreamsConfig.STORE_CONTEO_POR_TIPO));
        return respuesta;
    }

    private <V> Map<String, V> leerStore(KafkaStreams streams, String storeName) {
        Map<String, V> datos = new HashMap<>();
        ReadOnlyKeyValueStore<String, V> store = streams.store(
                StoreQueryParameters.fromNameAndType(storeName, QueryableStoreTypes.keyValueStore())
        );
        try (KeyValueIterator<String, V> it = store.all()) {
            while (it.hasNext()) {
                var entry = it.next();
                datos.put(entry.key, entry.value);
            }
        }
        return datos;
    }
}
