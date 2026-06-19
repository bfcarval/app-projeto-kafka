package com.app.projeto.kafka.producer

import com.exemplo.kafka.avro.PedidoAvro
import com.exemplo.kafka.controller.PedidoDTO
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service

@Service
class PedidoProducer(
    private val kafkaTemplate: KafkaTemplate<String, PedidoAvro>,
    @Value("\${app.topic}") private val topic: String
) {

    fun enviarPedido(dto: PedidoDTO) {
        val pedidoAvro = PedidoAvro.newBuilder()
            .setId(dto.id)
            .setProduto(dto.produto)
            .setValor(dto.valor)
            .build()

        println("======> Enviando Avro para o Kafka: ${pedidoAvro.produto}")
        kafkaTemplate.send(topic, pedidoAvro.id.toString(), pedidoAvro)
    }
}