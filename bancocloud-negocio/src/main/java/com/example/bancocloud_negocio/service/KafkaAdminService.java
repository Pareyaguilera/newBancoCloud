package com.example.bancocloud_negocio.service;

import com.example.bancocloud_negocio.dto.TopicInfoDto;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.GroupListing;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.NewPartitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class KafkaAdminService {

    private final KafkaAdmin kafkaAdmin;

    public KafkaAdminService(KafkaAdmin kafkaAdmin) {
        this.kafkaAdmin = kafkaAdmin;
    }

    public List<TopicInfoDto> listarTopicos() throws Exception {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            Set<String> nombres = client.listTopics().names().get();
            List<String> topicosUsuario = nombres.stream()
                    .filter(n -> !n.startsWith("__"))
                    .sorted()
                    .toList();

            if (topicosUsuario.isEmpty()) {
                return Collections.emptyList();
            }

            Map<String, TopicDescription> descripciones = client.describeTopics(topicosUsuario).allTopicNames().get();

            List<ConfigResource> recursos = topicosUsuario.stream()
                    .map(n -> new ConfigResource(ConfigResource.Type.TOPIC, n))
                    .toList();
            Map<ConfigResource, Config> configs = client.describeConfigs(recursos).all().get();

            List<TopicInfoDto> resultado = new ArrayList<>();
            for (String nombre : topicosUsuario) {
                TopicDescription desc = descripciones.get(nombre);
                Config config = configs.get(new ConfigResource(ConfigResource.Type.TOPIC, nombre));

                int particiones = desc.partitions().size();
                int replicas = desc.partitions().isEmpty() ? 0 : desc.partitions().get(0).replicas().size();
                String retentionMs = config.get(TopicConfig.RETENTION_MS_CONFIG) != null
                        ? config.get(TopicConfig.RETENTION_MS_CONFIG).value() : "N/A";
                String cleanupPolicy = config.get(TopicConfig.CLEANUP_POLICY_CONFIG) != null
                        ? config.get(TopicConfig.CLEANUP_POLICY_CONFIG).value() : "N/A";

                resultado.add(new TopicInfoDto(nombre, particiones, replicas, retentionMs, cleanupPolicy));
            }
            return resultado;
        }
    }

    public void crearTopico(String nombre, int particiones, short replicas, String retencionMs) throws Exception {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            NewTopic nuevo = new NewTopic(nombre, particiones, replicas);
            Map<String, String> configs = new HashMap<>();
            if (retencionMs != null && !retencionMs.isBlank()) {
                configs.put(TopicConfig.RETENTION_MS_CONFIG, retencionMs);
            }
            nuevo.configs(configs);
            client.createTopics(Collections.singletonList(nuevo)).all().get();
        }
    }

    public void eliminarTopico(String nombre) throws Exception {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            client.deleteTopics(Collections.singletonList(nombre)).all().get();
        }
    }

    public List<String> listarConsumerGroups() throws Exception {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            return client.listGroups().all().get().stream()
                    .map(GroupListing::groupId)
                    .sorted()
                    .toList();
        }
    }

    public void modificarTopico(String nombre, Integer nuevasParticiones, String nuevaRetencionMs) throws Exception {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            if (nuevasParticiones != null && nuevasParticiones > 0) {
                TopicDescription desc = client.describeTopics(Collections.singletonList(nombre))
                        .allTopicNames().get().get(nombre);
                if (nuevasParticiones > desc.partitions().size()) {
                    client.createPartitions(Collections.singletonMap(nombre, NewPartitions.increaseTo(nuevasParticiones)))
                            .all().get();
                }
            }

            if (nuevaRetencionMs != null && !nuevaRetencionMs.isBlank()) {
                ConfigResource resource = new ConfigResource(ConfigResource.Type.TOPIC, nombre);
                AlterConfigOp op = new AlterConfigOp(
                        new ConfigEntry(TopicConfig.RETENTION_MS_CONFIG, nuevaRetencionMs),
                        AlterConfigOp.OpType.SET
                );
                client.incrementalAlterConfigs(Collections.singletonMap(resource, Collections.singletonList(op)))
                        .all().get();
            }
        }
    }

}