package com.example.kafkademo.config;

import java.util.Map;

import com.example.kafkademo.model.OrderEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class KafkaConfig {

	/** Topic for JSON order events. */
	public static final String ORDERS_TOPIC = "orders";

	/** Topic for the simple plain-text example. */
	public static final String PLAIN_TOPIC = "plain-messages";

	/**
	 * Spring creates this topic at startup if it doesn't exist.
	 * 3 partitions = up to 3 consumers in one group can work in parallel
	 * (needed for the concurrency="3" example in the consumer).
	 * 1 replica because our docker-compose has a single broker.
	 */
	@Bean
	NewTopic ordersTopic() {
		return TopicBuilder.name(ORDERS_TOPIC).partitions(3).replicas(1).build();
	}

	@Bean
	NewTopic plainTopic() {
		return TopicBuilder.name(PLAIN_TOPIC).partitions(1).replicas(1).build();
	}

	/**
	 * JSON template: values are serialized with the serializer from application.properties.
	 * (Boot's auto-configured KafkaTemplate backs off once we define any KafkaTemplate bean,
	 * so we declare both templates ourselves.)
	 */
	@Bean
	KafkaTemplate<String, OrderEvent> orderKafkaTemplate(KafkaProperties properties) {
		return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(properties.buildProducerProperties()));
	}

	/**
	 * Plain-text template: same properties, but the VALUE serializer is overridden
	 * with StringSerializer.
	 */
	@Bean
	KafkaTemplate<String, String> stringKafkaTemplate(KafkaProperties properties) {
		Map<String, Object> config = properties.buildProducerProperties();
		config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(config));
	}

}
