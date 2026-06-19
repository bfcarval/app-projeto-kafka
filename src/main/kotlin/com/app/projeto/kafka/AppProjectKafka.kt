package com.app.projeto.kafka

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.kafka.annotation.EnableKafka

@EnableKafka
@SpringBootApplication
class AppProjetoKafkaApplication

fun main(args: Array<String>) {
	runApplication<AppProjetoKafkaApplication>(*args)
}
