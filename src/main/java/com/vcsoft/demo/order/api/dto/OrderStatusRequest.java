package com.vcsoft.demo.order.api.dto;

import jakarta.validation.constraints.NotBlank;

public class OrderStatusRequest {
    @NotBlank
    private String orderId;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
}
