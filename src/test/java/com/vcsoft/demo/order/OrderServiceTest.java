package com.vcsoft.demo.order;

import com.vcsoft.demo.order.application.dto.CancelOrderCommand;
import com.vcsoft.demo.order.application.dto.CreateOrderCommand;
import com.vcsoft.demo.order.application.service.OrderNotFoundException;
import com.vcsoft.demo.order.application.service.OrderService;
import com.vcsoft.demo.order.domain.Order;
import com.vcsoft.demo.order.domain.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository);
    }

    @Test
    void shouldCreateOrder() {
        var item = new CreateOrderCommand.LineItem("Product A", 1, BigDecimal.TEN);
        var command = new CreateOrderCommand("idem-1", "customer-1", "notes", List.of(item));

        when(orderRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.empty());
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.execute(command);

        assertThat(response.getId()).isNotBlank();
        assertThat(response.getStatus()).hasToString("CREATED");
        assertThat(response.getCustomerId()).isEqualTo("customer-1");
        assertThat(response.getItems()).hasSize(1);
        verify(orderRepository).save(any());
    }

    @Test
    void shouldReturnExistingOrderForDuplicateIdempotencyKey() {
        var existing = mock(Order.class);
        when(existing.getId()).thenReturn("order-1");
        when(existing.getIdempotencyKey()).thenReturn("idem-1");
        when(existing.getCustomerId()).thenReturn("customer-1");
        when(existing.getStatus()).thenReturn(com.vcsoft.demo.order.domain.OrderStatus.CREATED);
        when(existing.getItems()).thenReturn(List.of());
        when(existing.getTotal()).thenReturn(BigDecimal.ZERO);
        when(existing.getCreatedAt()).thenReturn(java.time.Instant.now());
        when(existing.getUpdatedAt()).thenReturn(java.time.Instant.now());
        when(existing.getNotes()).thenReturn("existing");

        when(orderRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        var item = new CreateOrderCommand.LineItem("Product A", 1, BigDecimal.TEN);
        var command = new CreateOrderCommand("idem-1", "customer-1", "notes", List.of(item));

        var response = orderService.execute(command);

        assertThat(response.getId()).isEqualTo("order-1");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldCancelOrder() {
        var order = new Order("idem-cancel", "customer-1", "to cancel",
            List.of(new com.vcsoft.demo.order.domain.OrderLineItem("Item", 1, BigDecimal.TEN)));

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var command = new CancelOrderCommand(order.getId());
        var response = orderService.execute(command);

        assertThat(response.getStatus()).hasToString("CANCELLED");
        verify(orderRepository).save(any());
    }

    @Test
    void shouldThrowWhenCancellingNonExistentOrder() {
        when(orderRepository.findById("not-found")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.execute(new CancelOrderCommand("not-found")))
            .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void shouldFindOrderById() {
        var order = new Order("idem-find", "customer-1", "find me",
            List.of(new com.vcsoft.demo.order.domain.OrderLineItem("Item", 1, BigDecimal.TEN)));

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        var response = orderService.findById(order.getId());

        assertThat(response.getId()).isEqualTo(order.getId());
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        when(orderRepository.findById("not-found")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById("not-found"))
            .isInstanceOf(OrderNotFoundException.class);
    }
}
