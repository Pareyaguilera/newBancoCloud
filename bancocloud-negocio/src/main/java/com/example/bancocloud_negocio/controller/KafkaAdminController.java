package com.example.bancocloud_negocio.controller;

import com.example.bancocloud_negocio.dto.TopicRequestDto;
import com.example.bancocloud_negocio.dto.TransferenciaEventoDto;
import com.example.bancocloud_negocio.service.KafkaAdminService;
import com.example.bancocloud_negocio.service.KafkaEventProducer;
import com.example.bancocloud_negocio.service.KafkaStreamsQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/kafka")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class KafkaAdminController {

    private final KafkaAdminService kafkaAdminService;
    private final KafkaEventProducer kafkaEventProducer;
    private final KafkaStreamsQueryService kafkaStreamsQueryService;

    public KafkaAdminController(KafkaAdminService kafkaAdminService,
                                KafkaEventProducer kafkaEventProducer,
                                KafkaStreamsQueryService kafkaStreamsQueryService) {
        this.kafkaAdminService = kafkaAdminService;
        this.kafkaEventProducer = kafkaEventProducer;
        this.kafkaStreamsQueryService = kafkaStreamsQueryService;
    }

    @GetMapping("/topicos")
    public ResponseEntity<?> listarTopicos() {
        try {
            return ResponseEntity.ok(kafkaAdminService.listarTopicos());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al listar tópicos: " + e.getMessage());
        }
    }

    @PostMapping("/topicos")
    public ResponseEntity<?> crearTopico(@RequestBody TopicRequestDto request) {
        try {
            kafkaAdminService.crearTopico(
                    request.getNombre(),
                    request.getParticiones(),
                    request.getReplicas(),
                    request.getRetencionMs()
            );
            return ResponseEntity.ok("Tópico '" + request.getNombre() + "' creado correctamente.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear tópico: " + e.getMessage());
        }
    }

    @DeleteMapping("/topicos/{nombre}")
    public ResponseEntity<?> eliminarTopico(@PathVariable String nombre) {
        try {
            kafkaAdminService.eliminarTopico(nombre);
            return ResponseEntity.ok("Tópico '" + nombre + "' eliminado correctamente.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar tópico: " + e.getMessage());
        }
    }

    @GetMapping("/consumer-groups")
    public ResponseEntity<?> listarConsumerGroups() {
        try {
            return ResponseEntity.ok(kafkaAdminService.listarConsumerGroups());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al listar consumer groups: " + e.getMessage());
        }
    }

    @PostMapping("/test-dlt")
    public ResponseEntity<String> probarDlt() {
        TransferenciaEventoDto eventoInvalido = new TransferenciaEventoDto(
                9999, "CUENTA-ERROR", "CUENTA-DESTINO", -100.0, "CREADA", LocalDateTime.now().toString()
        );
        kafkaEventProducer.publicarEventoTransferencia(eventoInvalido);
        return ResponseEntity.ok("Evento inválido enviado. Revisa consola (2 reintentos) y el tópico transferencias-eventos.DLT en Kafka-UI.");
    }

    @PutMapping("/topicos/{nombre}")
    public ResponseEntity<?> modificarTopico(@PathVariable String nombre, @RequestBody TopicRequestDto request) {
        try {
            kafkaAdminService.modificarTopico(
                    nombre,
                    request.getParticiones(),
                    request.getRetencionMs()
            );
            return ResponseEntity.ok("Tópico '" + nombre + "' modificado correctamente.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al modificar tópico: " + e.getMessage());
        }
    }

    @GetMapping("/streams/metricas")
    public ResponseEntity<?> obtenerMetricasStreams() {
        try {
            return ResponseEntity.ok(kafkaStreamsQueryService.obtenerMetricasTiempoReal());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error al consultar métricas de Kafka Streams: " + e.getMessage());
        }
    }
}