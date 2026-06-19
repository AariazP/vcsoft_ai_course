package com.vcsoft.demo.order.application.dto;

import com.vcsoft.demo.order.domain.Order;
import com.vcsoft.demo.order.domain.OrderLineItem;
import com.vcsoft.demo.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {
    private final String id;
    private final String idempotencyKey;
    private final OrderStatus status;
    private final String customerId;
    private final String notes;
    private final BigDecimal total;
    private final List<ItemResponse> items;
    private final Instant createdAt;
    private final Instant updatedAt;

    public OrderResponse(String id, String idempotencyKey, OrderStatus status, String customerId,
                         String notes, BigDecimal total, List<ItemResponse> items,
                         Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.status = status;
        this.customerId = customerId;
        this.notes = notes;
        this.total = total;
        this.items = items;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static OrderResponse fromDomain(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getIdempotencyKey(),
            order.getStatus(),
            order.getCustomerId(),
            order.getNotes(),
            order.getTotal(),
            order.getItems().stream().map(ItemResponse::fromDomain).toList(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }

    public String getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public OrderStatus getStatus() { return status; }
    public String getCustomerId() { return customerId; }
    public String getNotes() { return notes; }
    public BigDecimal getTotal() { return total; }
    public List<ItemResponse> getItems() { return items; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public static class ItemResponse {
        private final String id;
        private final String productName;
        private final int quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal subtotal;

        public ItemResponse(String id, String productName, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
            this.id = id;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = subtotal;
        }

        public static ItemResponse fromDomain(OrderLineItem item) {
            return new ItemResponse(item.getId(), item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
        }

        public String getId() { return id; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
