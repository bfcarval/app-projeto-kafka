# App Projeto Kafka (Spring Boot + Kotlin + Avro + Schema Registry)

Este projeto demonstra a integração de uma aplicação **Spring Boot 4.x** desenvolvida em **Kotlin** com o ecossistema **Apache Kafka**, utilizando **Apache Avro** para serialização de mensagens e o **Confluent Schema Registry** para governança e versionamento de schemas.

A aplicação implementa um fluxo completo de mensageria:

* **Producer** responsável por validar e publicar eventos do tipo `PedidoAvro`;
* **Consumer** configurado com `ErrorHandlingDeserializer` para garantir maior resiliência no processamento de mensagens.

---

## Visão Geral da Arquitetura

```text
┌─────────────┐
│ REST API    │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Producer    │
└──────┬──────┘
       │ Avro
       ▼
┌─────────────┐
│ Kafka       │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Consumer    │
└─────────────┘

        ▲
        │
┌─────────────┐
│ Schema      │
│ Registry    │
└─────────────┘
```

---

## 🛠️ Pré-requisitos

Certifique-se de possuir os seguintes componentes instalados:

* Docker e Docker Compose
* Java 17 JDK
* IntelliJ IDEA
* cURL ou Postman

---

## Infraestrutura Local

Abra um terminal na raiz do projeto, onde se encontra o arquivo `docker-compose.yml`.

### Subir os containers

```bash
docker-compose up -d
```

### Verificar serviços em execução

```bash
docker ps
```

### Validar o Schema Registry

```bash
curl http://localhost:8081/subjects
```

Retorno esperado:

```json
[]
```

Ou uma lista contendo os schemas já registrados.

### Criar tópico manualmente (opcional)

```bash
docker exec -it kafka kafka-topics \
  --create \
  --bootstrap-server localhost:29092 \
  --replication-factor 1 \
  --partitions 1 \
  --topic topico-pedidos-avro
```

### Remover infraestrutura e volumes

```bash
docker-compose down -v
```

---

## Build e Execução da Aplicação

Antes da execução, o Gradle precisa gerar as classes a partir do schema Avro (`.avsc`).

### Gerar classes Avro e compilar

```bash
./gradlew clean generateAvroJava build -x test
```

### Executar a aplicação

```bash
./gradlew bootRun
```

---

## Configuração Kafka

A classe `KafkaConfig.kt` centraliza toda a configuração de integração com o Kafka e o Schema Registry.

### Configuração do Consumer

O consumidor utiliza:

* `ErrorHandlingDeserializer` para tratamento seguro de falhas de desserialização;
* `StringDeserializer` para leitura das chaves (`Key`);
* `KafkaAvroDeserializer` para desserialização dos eventos Avro;
* `SPECIFIC_AVRO_READER_CONFIG=true` para converter diretamente as mensagens para a classe `PedidoAvro`.

Além disso, o bean `kafkaListenerContainerFactory` é responsável por gerenciar os containers de consumo utilizados pelos métodos anotados com `@KafkaListener`.

### Configuração do Producer

O produtor utiliza:

* `KafkaAvroSerializer` para serializar e validar os eventos junto ao Schema Registry;
* `KafkaTemplate` como abstração principal para envio de mensagens.

---

## Principais Anotações Utilizadas

### Configuração (`KafkaConfig.kt`)

| Anotação         | Finalidade                                   |
| ---------------- | -------------------------------------------- |
| `@Configuration` | Define uma classe de configuração Spring     |
| `@Bean`          | Registra componentes gerenciados pelo Spring |
| `@Value`         | Injeta propriedades do `application.yml`     |

### Aplicação Principal

| Anotação                 | Finalidade                                |
| ------------------------ | ----------------------------------------- |
| `@SpringBootApplication` | Inicializa o contexto Spring Boot         |
| `@EnableKafka`           | Habilita suporte ao Kafka e aos listeners |

### Consumer

| Anotação                  | Finalidade                                              |
| ------------------------- | ------------------------------------------------------- |
| `@Component` / `@Service` | Registra a classe como bean Spring                      |
| `@KafkaListener`          | Configura o método para consumir mensagens de um tópico |

Exemplo:

```kotlin
@KafkaListener(
    topics = ["\${app.topic}"],
    groupId = "meu-grupo-pedidos"
)
```

> Alterar o `groupId` para um valor inédito fará com que o Kafka considere o consumidor como um novo grupo e releia as mensagens conforme a política configurada (`earliest`).

---

## Teste de Ponta a Ponta

### 1. Enviar um pedido

```bash
curl -X POST http://localhost:8080/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "id": "12345",
    "produto": "Teclado Mecânico",
    "valor": 450.00
  }'
```

### 2. Validar processamento

Logs esperados:

```text
======> Enviando Avro para o Kafka: Teclado Mecânico

... logs de conexão e validação ...

======> Consumido com sucesso via Avro e Schema Registry

ID: 12345
Produto: Teclado Mecânico
Valor: 450.0
```

### 3. Inspecionar mensagens diretamente no Kafka

```bash
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:29092 \
  --topic topico-pedidos-avro \
  --from-beginning
```

---

### Arquivos principais

| Arquivo             | Responsabilidade                     |
| ------------------- | ------------------------------------ |
| `PedidoAvro.avsc`   | Contrato Avro do evento              |
| `KafkaConfig.kt`    | Configuração Kafka e Schema Registry |
| `PedidoConsumer.kt` | Consumo das mensagens                |
| `application.yml`   | Configurações da aplicação           |

---

## Tecnologias Utilizadas

* Spring Boot 4.x
* Kotlin
* Apache Kafka
* Apache Avro
* Confluent Schema Registry
* Gradle
* Docker
* Docker Compose
