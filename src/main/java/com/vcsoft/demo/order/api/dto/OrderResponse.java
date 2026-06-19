package com.vcsoft.demo.order.api.dto;

import com.vcsoft.demo.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {
    private String id;
    private String idempotencyKey;
    private OrderStatus status;
    private String customerId;
    private String notes;
    private BigDecimal total;
    private List<ItemResponse> items;
    private Instant createdAt;
    private Instant updatedAt;

    public OrderResponse() {}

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

    public static OrderResponse fromApplication(com.vcsoft.demo.order.application.dto.OrderResponse appResponse) {
        var items = appResponse.getItems().stream()
            .map(i -> new ItemResponse(i.getId(), i.getProductName(), i.getQuantity(), i.getUnitPrice(), i.getSubtotal()))
            .toList();
        return new OrderResponse(
            appResponse.getId(), appResponse.getIdempotencyKey(), appResponse.getStatus(),
            appResponse.getCustomerId(), appResponse.getNotes(), appResponse.getTotal(),
            items, appResponse.getCreatedAt(), appResponse.getUpdatedAt()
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
        private String id;
        private String productName;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;

        public ItemResponse() {}

        public ItemResponse(String id, String productName, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
            this.id = id;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = subtotal;
        }

        public String getId() { return id; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
