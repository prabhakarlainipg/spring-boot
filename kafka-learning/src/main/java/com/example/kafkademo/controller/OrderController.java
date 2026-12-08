package com.example.kafkademo.controller;

import com.example.kafkademo.model.OrderEvent;
import com.example.kafkademo.producer.OrderProducer;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * "Order Service" entry point. A client places an order via HTTP;
 * instead of calling Inventory/Email/Payment directly, we publish an event to Kafka.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

	private final OrderProducer producer;

	public OrderController(OrderProducer producer) {
		this.producer = producer;
	}

	// curl -X POST localhost:8080/orders -H "Content-Type: application/json" -d '{"orderId":101,"status":"CREATED"}'
	@PostMapping
	public String create(@RequestBody OrderEvent event) {
		this.producer.sendOrderEvent(event);
		return "Order event published: " + event;
	}

	// Waits for Kafka's acknowledgement before replying.
	@PostMapping("/sync")
	public String createSync(@RequestBody OrderEvent event) throws Exception {
		this.producer.sendOrderEventAndWait(event);
		return "Order event acknowledged by Kafka: " + event;
	}

	// curl -X POST localhost:8080/orders/plain/hello
	@PostMapping("/plain/{message}")
	public String plain(@PathVariable String message) {
		this.producer.sendPlainMessage(message);
		return "Plain message published: " + message;
	}

}
