package com.example.kafkademo.consumer;

import com.example.kafkademo.config.KafkaConfig;
import com.example.kafkademo.model.OrderEvent;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * CONSUMER = receives messages from Kafka.
 * @KafkaListener does for Kafka what @RestController does for HTTP:
 * whenever a message arrives, Spring calls the method.
 *
 * Flow: Topic -> Broker -> Listener Container (managed by Spring) -> your method.
 */
@Component
public class OrderConsumer {

	/**
	 * Inventory service. Its own group ("inventory-group").
	 * Different groups each get EVERY message, so email-group below also sees the same event.
	 *
	 * The method parameter is OrderEvent, not String: Spring deserializes the JSON bytes automatically.
	 * concurrency="3" = 3 consumer threads (useful because the topic has 3 partitions).
	 * Inside one group, partitions are shared between consumers (instances/threads).
	 */
	@KafkaListener(topics = KafkaConfig.ORDERS_TOPIC, groupId = "inventory-group", concurrency = "3")
	public void inventory(OrderEvent event) {
		System.out.println("[Inventory] Reserving stock for " + event + " on " + Thread.currentThread().getName());
	}

	/** Email service. A different group, so it independently receives the same events. */
	@KafkaListener(topics = KafkaConfig.ORDERS_TOPIC, groupId = "email-group")
	public void email(OrderEvent event) {
		System.out.println("[Email] Sending confirmation for order " + event.getOrderId());
	}

	/**
	 * Plain-text example. This topic holds Strings, so we override the value deserializer
	 * for this listener only (the global default is JSON).
	 */
	@KafkaListener(topics = KafkaConfig.PLAIN_TOPIC, groupId = "plain-group",
			properties = "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer")
	public void plain(String message) {
		System.out.println("[Plain] Received: " + message);
	}

}
