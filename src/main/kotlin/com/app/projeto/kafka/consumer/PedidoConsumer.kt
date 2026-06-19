package com.app.projeto.kafka.consumer

import com.exemplo.kafka.avro.PedidoAvro
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class PedidoConsumer {

    @KafkaListener(topics = ["\${app.topic}"], groupId = "meu-grupo-pedidos-v2")
    fun consumir(record: ConsumerRecord<String, PedidoAvro>) {
        val pedido = record.value()
        println("======> Consumido com SUCESSO via Avro e Schema Registry!")
        println("ID: ${pedido.id}, Produto: ${pedido.produto}, Valor: R$${pedido.valor}")
    }
}