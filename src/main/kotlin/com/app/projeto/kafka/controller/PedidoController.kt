package com.app.projeto.kafka.controller

import com.exemplo.kafka.controller.PedidoDTO
import com.app.projeto.kafka.producer.PedidoProducer
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/pedidos")
class PedidoController(
    private val producer: PedidoProducer
) {

    @PostMapping
    fun criarPedido(@RequestBody dto: PedidoDTO): ResponseEntity<String> {
        producer.enviarPedido(dto)
        return ResponseEntity.ok("Pedido Avro enviado para o Kafka!")
    }
}