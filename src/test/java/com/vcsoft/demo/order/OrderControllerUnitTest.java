package com.vcsoft.demo.order;

import com.vcsoft.demo.order.api.OrderController;
import com.vcsoft.demo.order.api.dto.CreateOrderRequest;
import com.vcsoft.demo.order.application.dto.OrderResponse;
import com.vcsoft.demo.order.application.service.OrderService;
import com.vcsoft.demo.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.vcsoft.demo.order.application.dto.CreateOrderCommand;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerUnitTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController controller;

    @Test
    void shouldCreateOrder() {
        var appResponse = new OrderResponse("order-1", "idem-1", OrderStatus.CREATED,
            "customer-1", "notes", BigDecimal.TEN, List.of(), Instant.now(), Instant.now());
        when(orderService.execute(any(CreateOrderCommand.class))).thenReturn(appResponse);

        var request = new CreateOrderRequest();
        request.setIdempotencyKey("idem-1");
        request.setCustomerId("customer-1");

        var item = new CreateOrderRequest.ItemRequest();
        item.setProductName("Product");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.TEN);
        request.setItems(List.of(item));

        var response = controller.createOrder(request);

        assertThat(response.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("order-1");
        assertThat(response.getBody().getStatus()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    void shouldListOrders() {
        when(orderService.findAll()).thenReturn(List.of());

        var response = controller.listOrders();

        assertThat(response.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    void shouldGetOrderById() {
        var appResponse = new OrderResponse("order-1", "idem-1", OrderStatus.CREATED,
            "customer-1", "notes", BigDecimal.TEN, List.of(), Instant.now(), Instant.now());
        when(orderService.findById("order-1")).thenReturn(appResponse);

        var response = controller.getOrder("order-1");

        assertThat(response.getStatusCode()).isEqualTo(org.springframework.http.HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("order-1");
    }
}
