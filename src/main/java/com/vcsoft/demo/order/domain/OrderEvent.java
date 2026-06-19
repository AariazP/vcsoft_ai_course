package com.vcsoft.demo.order.domain;

import java.time.Instant;

public class OrderEvent {
    private final String id;
    private final String orderId;
    private final String type;
    private final Instant occurredAt;
    private final String data;

    public OrderEvent(String id, String orderId, String type, Instant occurredAt, String data) {
        this.id = id;
        this.orderId = orderId;
        this.type = type;
        this.occurredAt = occurredAt;
        this.data = data;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getType() {
        return type;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getData() {
        return data;
    }
}
