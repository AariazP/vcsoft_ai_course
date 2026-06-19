package com.vcsoft.demo.order.application.dto;

import java.math.BigDecimal;
import java.util.List;

public class CreateOrderCommand {
    private final String idempotencyKey;
    private final String customerId;
    private final String notes;
    private final List<LineItem> items;

    public CreateOrderCommand(String idempotencyKey, String customerId, String notes, List<LineItem> items) {
        this.idempotencyKey = idempotencyKey;
        this.customerId = customerId;
        this.notes = notes;
        this.items = items;
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public String getCustomerId() { return customerId; }
    public String getNotes() { return notes; }
    public List<LineItem> getItems() { return items; }

    public static class LineItem {
        private final String productName;
        private final int quantity;
        private final BigDecimal unitPrice;

        public LineItem(String productName, int quantity, BigDecimal unitPrice) {
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
    }
}
