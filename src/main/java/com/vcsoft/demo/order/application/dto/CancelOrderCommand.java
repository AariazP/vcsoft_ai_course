package com.vcsoft.demo.order.application.dto;

public class CancelOrderCommand {
    private final String orderId;

    public CancelOrderCommand(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() { return orderId; }
}
