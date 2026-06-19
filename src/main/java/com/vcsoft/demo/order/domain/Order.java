package com.vcsoft.demo.order.domain;

import com.vcsoft.demo.order.domain.exception.OrderDomainException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {
    private final String id;
    private final String idempotencyKey;
    private OrderStatus status;
    private final List<OrderLineItem> items;
    private final String customerId;
    private final String notes;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<OrderEvent> events;

    public Order(String idempotencyKey, String customerId, String notes, List<OrderLineItem> items) {
        this.id = UUID.randomUUID().toString();
        this.idempotencyKey = idempotencyKey;
        this.status = OrderStatus.CREATED;
        this.customerId = customerId;
        this.notes = notes;
        this.items = new ArrayList<>(items);
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.events = new ArrayList<>();
        this.events.add(new OrderEvent(
            UUID.randomUUID().toString(),
            this.id,
            "OrderCreated",
            this.createdAt,
            "Order created with " + items.size() + " items"
        ));
    }

    public Order(String id, String idempotencyKey, OrderStatus status, String customerId, String notes,
                 List<OrderLineItem> items, Instant createdAt, Instant updatedAt, List<OrderEvent> events) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.status = status;
        this.customerId = customerId;
        this.notes = notes;
        this.items = new ArrayList<>(items);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.events = new ArrayList<>(events);
    }

    public void validate() {
        if (status != OrderStatus.CREATED) {
            throw new OrderDomainException("Only orders in CREATED state can be validated");
        }
        if (items.isEmpty()) {
            throw new OrderDomainException("Order must have at least one item");
        }
        this.status = OrderStatus.VALIDATED;
        this.updatedAt = Instant.now();
        this.events.add(new OrderEvent(
            UUID.randomUUID().toString(), this.id, "OrderValidated", this.updatedAt, "Order validated"
        ));
    }

    public void process() {
        if (status != OrderStatus.VALIDATED) {
            throw new OrderDomainException("Only orders in VALIDATED state can be processed");
        }
        this.status = OrderStatus.PROCESSING;
        this.updatedAt = Instant.now();
        this.events.add(new OrderEvent(
            UUID.randomUUID().toString(), this.id, "OrderProcessing", this.updatedAt, "Order processing"
        ));
    }

    public void complete() {
        if (status != OrderStatus.PROCESSING) {
            throw new OrderDomainException("Only orders in PROCESSING state can be completed");
        }
        this.status = OrderStatus.COMPLETED;
        this.updatedAt = Instant.now();
        this.events.add(new OrderEvent(
            UUID.randomUUID().toString(), this.id, "OrderCompleted", this.updatedAt, "Order completed"
        ));
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED) {
            throw new OrderDomainException("Cannot cancel a completed order");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new OrderDomainException("Order is already cancelled");
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
        this.events.add(new OrderEvent(
            UUID.randomUUID().toString(), this.id, "OrderCancelled", this.updatedAt, "Order cancelled"
        ));
    }

    public BigDecimal getTotal() {
        return items.stream()
            .map(OrderLineItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public OrderStatus getStatus() { return status; }
    public String getCustomerId() { return customerId; }
    public String getNotes() { return notes; }
    public List<OrderLineItem> getItems() { return Collections.unmodifiableList(items); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<OrderEvent> getEvents() { return Collections.unmodifiableList(events); }
}
