package com.vcsoft.demo.order.api;

import com.vcsoft.demo.order.api.dto.CancelOrderRequest;
import com.vcsoft.demo.order.api.dto.CreateOrderRequest;
import com.vcsoft.demo.order.api.dto.OrderResponse;
import com.vcsoft.demo.order.api.dto.OrderStatusRequest;
import com.vcsoft.demo.order.application.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        var result = orderService.execute(request.toCommand());
        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.fromApplication(result));
    }

    @GetMapping
    public ResponseEntity<java.util.List<OrderResponse>> listOrders() {
        var orders = orderService.findAll().stream()
            .map(OrderResponse::fromApplication)
            .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String id) {
        var result = orderService.findById(id);
        return ResponseEntity.ok(OrderResponse.fromApplication(result));
    }

    @PostMapping("/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@Valid @RequestBody CancelOrderRequest request) {
        var result = orderService.execute(request.toCommand());
        return ResponseEntity.ok(OrderResponse.fromApplication(result));
    }

    @PostMapping("/{id}/process")
    public ResponseEntity<OrderResponse> processOrder(@PathVariable String id) {
        orderService.processOrder(id);
        var result = orderService.findById(id);
        return ResponseEntity.ok(OrderResponse.fromApplication(result));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<OrderResponse> completeOrder(@PathVariable String id) {
        orderService.completeOrder(id);
        var result = orderService.findById(id);
        return ResponseEntity.ok(OrderResponse.fromApplication(result));
    }
}
