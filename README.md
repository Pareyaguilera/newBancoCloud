# BancoCloud - Integración Apache Kafka + RabbitMQ

Aplicación full-stack de transferencias bancarias desarrollada con **Spring Boot 4**, **Angular (Standalone)**, **AWS Cognito**, **MySQL (AWS RDS)**, **RabbitMQ** y **Apache Kafka (clúster de 2 brokers en modo KRaft)**.

---

## Mapa de la Rúbrica en el Backend (`bancocloud-negocio/`)

| Punto de la Rúbrica | Ubicación exacta | Descripción |
| :--- | :--- | :--- |
| **1. Clúster Kafka (2 Brokers KRaft) + Kafka-UI** | `docker-compose.yaml` y `bancocloud-negocio/src/main/resources/application.yml` | Despliegue de 2 brokers Kafka en modo KRaft (`localhost:9092`, `localhost:9093`) con factor de replicación 2 y Kafka-UI en `http://localhost:8090`. |
| **2. Configuración de Tópicos y Serialización JSON** | `bancocloud-negocio/src/main/java/com/example/bancocloud_negocio/config/KafkaConfig.java` y `application.yml` | Definición de tópicos (`transferencias-eventos`, `alertas-fraude`, `transferencias-eventos.DLT`) con 3 particiones y 2 réplicas, usando `JacksonJsonSerializer` / `JacksonJsonDeserializer`. |
| **3. Productor de Eventos (Producer)** | `service/KafkaEventProducer.java`, `dto/TransferenciaEventoDto.java` y `dto/AlertaFraudeDto.java` | Publicación asíncrona de eventos de transferencias y alertas de fraude hacia Kafka. |
| **4. Coexistencia con RabbitMQ en Negocio** | `controller/TransferenciaController.java` | Mantiene intacto el flujo original de RabbitMQ (`TransferenciaProducer.java`) y dispara en paralelo los eventos hacia Apache Kafka. |
| **5. Consumidores, Consumer Groups y Analítica** | `consumer/TransferenciaKafkaConsumer.java`, `consumer/AlertasKafkaConsumer.java` y `service/AnaliticaNegocioService.java` | Procesamiento concurrente en 3 consumer groups (`grupo-analitica`, `grupo-auditoria`, `grupo-alertas`) y lógica de detección/analítica de negocio. |
| **6. Manejo de Errores, Reintentos y DLT** | `config/KafkaConfig.java` y `consumer/TransferenciaKafkaConsumer.java` | Reintentos automáticos ante payloads inválidos (ej. monto negativo) con enrutamiento automático al Dead Letter Topic (`transferencias-eventos.DLT`). |
| **7. Administración Dinámica con `AdminClient`** | `service/KafkaAdminService.java`, `dto/TopicRequestDto.java` y `dto/TopicInfoDto.java` | Listado de tópicos (particiones, réplicas, retención y política), creación/eliminación dinámica y consulta de consumer groups activos. |
| **8. API REST de Administración Kafka** | `controller/KafkaAdminController.java` | Endpoints bajo `/api/admin/kafka`: `GET /topicos`, `POST /topicos`, `DELETE /topicos/{nombre}`, `GET /consumer-groups` y `POST /test-dlt`. |
| **9. Módulo RabbitMQ (Preexistente e Intacto)** | `config/RabbitMQConfig.java`, `consumer/TransferenciaConsumer.java`, `service/RabbitMqAdminService.java` y `controller/RabbitMqAdminController.java` | Gestión original de colas, exchanges, bindings y ACK manual operativa sin modificaciones destructivas. |
| **10. Autenticación y Persistencia Cloud** | `controller/AuthController.java`, `service/AuthService.java`, `entity/` y `repository/` | Autenticación con AWS Cognito (`USER_PASSWORD_AUTH`) y base de datos MySQL en AWS RDS. |

---

## Integración Frontend (`frontend/`)

* **Servicio HTTP:** `frontend/src/app/services/transferencia.service.ts`
* **Consola de Administración Kafka:** `frontend/src/app/components/admin-kafka/`
* **Rutas y Navegación:** `frontend/src/app/app.routes.ts` (`/admin/kafka`) y `frontend/src/app/components/admin-dashboard/admin-dashboard.component.html`

---

## Ejecución Rápida

1. **Infraestructura:** `docker compose up -d`
2. **Backend:** Ejecutar `BancocloudNegocioApplication` (`http://localhost:8080`)
3. **Frontend:** Dentro de `frontend/`, ejecutar `npm start` (`http://localhost:4200`)
