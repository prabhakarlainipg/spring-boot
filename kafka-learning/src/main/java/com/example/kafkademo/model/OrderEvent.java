package com.example.kafkademo.model;

/**
 * The EVENT we publish to Kafka. It says "something happened to an order".
 * Kafka stores bytes, so the producer turns this object into JSON like
 * {"orderId":101,"status":"CREATED"} and the consumer turns it back.
 *
 * Needs a no-arg constructor + getters/setters so Jackson can (de)serialize it.
 */
public class OrderEvent {

	private Long orderId;

	private String status;

	public OrderEvent() {
	}

	public OrderEvent(Long orderId, String status) {
		this.orderId = orderId;
		this.status = status;
	}

	public Long getOrderId() {
		return this.orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "OrderEvent{orderId=" + this.orderId + ", status='" + this.status + "'}";
	}

}
