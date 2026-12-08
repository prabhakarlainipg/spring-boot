package com.example.kafkademo.producer;

import com.example.kafkademo.config.KafkaConfig;
import com.example.kafkademo.model.OrderEvent;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * PRODUCER = the application that publishes messages to Kafka.
 *
 * Flow: this class -> KafkaTemplate -> Kafka broker -> topic.
 * Think: JdbcTemplate talks to a database, KafkaTemplate talks to Kafka.
 */
@Service
public class OrderProducer {

	// <String, OrderEvent> = key type, value type. Defined in KafkaConfig from
	// spring.kafka.* properties, so the value is serialized to JSON.
	private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

	// Plain-text template (defined in KafkaConfig).
	private final KafkaTemplate<String, String> stringKafkaTemplate;

	public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate,
			@Qualifier("stringKafkaTemplate") KafkaTemplate<String, String> stringKafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
		this.stringKafkaTemplate = stringKafkaTemplate;
	}

	/**
	 * Send a JSON event WITH a key, asynchronously, and log the result in a callback.
	 *
	 * Key = orderId. Same key -> same partition -> messages for one order stay in order.
	 * Business keys (orderId, customerId, accountId) are the usual choice.
	 */
	public void sendOrderEvent(OrderEvent event) {
		String key = String.valueOf(event.getOrderId());

		// send() returns immediately (async); Kafka writes in the background.
		// whenComplete() runs later, when Kafka acknowledged (or failed).
		this.kafkaTemplate.send(KafkaConfig.ORDERS_TOPIC, key, event).whenComplete((result, ex) -> {
			if (ex == null) {
				System.out.println("[Producer] Sent " + event + " -> partition "
						+ result.getRecordMetadata().partition() + ", offset " + result.getRecordMetadata().offset());
			}
			else {
				System.err.println("[Producer] FAILED to send " + event + ": " + ex.getMessage());
			}
		});
	}

	/**
	 * Synchronous send: .get() blocks until Kafka acknowledges.
	 * Slower, but you know for sure whether the message was accepted.
	 */
	public void sendOrderEventAndWait(OrderEvent event) throws Exception {
		String key = String.valueOf(event.getOrderId());
		this.kafkaTemplate.send(KafkaConfig.ORDERS_TOPIC, key, event).get();
		System.out.println("[Producer] Kafka acknowledged " + event);
	}

	/** Simplest possible send: topic + plain String value, no key (partition chosen automatically). */
	public void sendPlainMessage(String message) {
		this.stringKafkaTemplate.send(KafkaConfig.PLAIN_TOPIC, message);
	}

}
