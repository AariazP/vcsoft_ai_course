package com.vcsoft.demo.order.application.service;

import com.vcsoft.demo.order.application.dto.CancelOrderCommand;
import com.vcsoft.demo.order.application.dto.CreateOrderCommand;
import com.vcsoft.demo.order.application.dto.OrderResponse;
import com.vcsoft.demo.order.application.port.in.CancelOrderUseCase;
import com.vcsoft.demo.order.application.port.in.CreateOrderUseCase;
import com.vcsoft.demo.order.application.port.in.GetOrderUseCase;
import com.vcsoft.demo.order.domain.Order;
import com.vcsoft.demo.order.domain.OrderLineItem;
import com.vcsoft.demo.order.domain.OrderRepository;
import java.util.List;

public class OrderService implements CreateOrderUseCase, CancelOrderUseCase, GetOrderUseCase {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderResponse execute(CreateOrderCommand command) {
        var existing = orderRepository.findByIdempotencyKey(command.getIdempotencyKey());
        if (existing.isPresent()) {
            return OrderResponse.fromDomain(existing.get());
        }

        var items = command.getItems().stream()
            .map(i -> new OrderLineItem(i.getProductName(), i.getQuantity(), i.getUnitPrice()))
            .toList();

        var order = new Order(
            command.getIdempotencyKey(),
            command.getCustomerId(),
            command.getNotes(),
            items
        );

        var saved = orderRepository.save(order);
        return OrderResponse.fromDomain(saved);
    }

    @Override
    public OrderResponse execute(CancelOrderCommand command) {
        var order = orderRepository.findById(command.getOrderId())
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + command.getOrderId()));

        order.cancel();
        var saved = orderRepository.save(order);
        return OrderResponse.fromDomain(saved);
    }

    @Override
    public OrderResponse findById(String id) {
        var order = orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
        return OrderResponse.fromDomain(order);
    }

    @Override
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
            .map(OrderResponse::fromDomain)
            .toList();
    }

    public void processOrder(String orderId) {
        var order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.process();
        orderRepository.save(order);
    }

    public void completeOrder(String orderId) {
        var order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        order.complete();
        orderRepository.save(order);
    }
}
