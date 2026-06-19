package com.vcsoft.demo.order.api.dto;

import com.vcsoft.demo.order.application.dto.CancelOrderCommand;
import jakarta.validation.constraints.NotBlank;

public class CancelOrderRequest {

    @NotBlank
    private String orderId;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public CancelOrderCommand toCommand() {
        return new CancelOrderCommand(orderId);
    }
}
