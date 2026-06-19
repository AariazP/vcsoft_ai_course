package com.vcsoft.demo.order;

import com.vcsoft.demo.order.domain.Order;
import com.vcsoft.demo.order.domain.OrderLineItem;
import com.vcsoft.demo.order.domain.OrderStatus;
import com.vcsoft.demo.order.domain.exception.OrderDomainException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class OrderTest {

    private Order createValidOrder() {
        var item = new OrderLineItem("Product A", 2, BigDecimal.valueOf(50));
        return new Order("idem-1", "customer-1", "test order", List.of(item));
    }

    @Test
    void shouldCreateOrderWithCreatedStatus() {
        var order = createValidOrder();

        assertThat(order.getId()).isNotBlank();
        assertThat(order.getIdempotencyKey()).isEqualTo("idem-1");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getCustomerId()).isEqualTo("customer-1");
        assertThat(order.getNotes()).isEqualTo("test order");
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getTotal()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(order.getCreatedAt()).isNotNull();
        assertThat(order.getUpdatedAt()).isNotNull();
        assertThat(order.getEvents()).hasSize(1);
        assertThat(order.getEvents().get(0).getType()).isEqualTo("OrderCreated");
    }

    @Test
    void shouldTransitionFromCreatedToValidated() {
        var order = createValidOrder();

        order.validate();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.VALIDATED);
        assertThat(order.getEvents()).hasSize(2);
        assertThat(order.getEvents().get(1).getType()).isEqualTo("OrderValidated");
    }

    @Test
    void shouldTransitionFromValidatedToProcessing() {
        var order = createValidOrder();
        order.validate();

        order.process();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSING);
        assertThat(order.getEvents()).hasSize(3);
    }

    @Test
    void shouldTransitionFromProcessingToCompleted() {
        var order = createValidOrder();
        order.validate();
        order.process();

        order.complete();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(order.getEvents()).hasSize(4);
    }

    @Test
    void shouldCancelFromAnyState() {
        var order = createValidOrder();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldCancelFromValidated() {
        var order = createValidOrder();
        order.validate();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldCancelFromProcessing() {
        var order = createValidOrder();
        order.validate();
        order.process();
        order.cancel();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldNotCancelCompletedOrder() {
        var order = createValidOrder();
        order.validate();
        order.process();
        order.complete();

        assertThatThrownBy(order::cancel)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("Cannot cancel a completed order");
    }

    @Test
    void shouldNotCancelAlreadyCancelledOrder() {
        var order = createValidOrder();
        order.cancel();

        assertThatThrownBy(order::cancel)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("already cancelled");
    }

    @Test
    void shouldNotValidateWithoutItems() {
        var order = new Order("idem-2", "customer-1", "no items", List.of());

        assertThatThrownBy(order::validate)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("at least one item");
    }

    @Test
    void shouldNotValidateFromNonCreatedState() {
        var order = createValidOrder();
        order.validate();
        order.process();

        assertThatThrownBy(order::validate)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("CREATED");
    }

    @Test
    void shouldNotProcessFromCreatedState() {
        var order = createValidOrder();

        assertThatThrownBy(order::process)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("VALIDATED");
    }

    @Test
    void shouldNotCompleteFromCreatedState() {
        var order = createValidOrder();

        assertThatThrownBy(order::complete)
            .isInstanceOf(OrderDomainException.class)
            .hasMessageContaining("PROCESSING");
    }
}
