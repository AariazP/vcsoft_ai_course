package com.vcsoft.demo.order.api.dto;

import com.vcsoft.demo.order.application.dto.CreateOrderCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public class CreateOrderRequest {

    @NotBlank
    private String idempotencyKey;

    @NotBlank
    private String customerId;

    private String notes;

    @NotEmpty
    private List<ItemRequest> items;

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<ItemRequest> getItems() { return items; }
    public void setItems(List<ItemRequest> items) { this.items = items; }

    public CreateOrderCommand toCommand() {
        var lineItems = items.stream()
            .map(i -> new CreateOrderCommand.LineItem(i.getProductName(), i.getQuantity(), i.getUnitPrice()))
            .toList();
        return new CreateOrderCommand(idempotencyKey, customerId, notes, lineItems);
    }

    public static class ItemRequest {
        @NotBlank
        private String productName;

        @Positive
        private int quantity;

        @Positive
        private BigDecimal unitPrice;

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    }
}
