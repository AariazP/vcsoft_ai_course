package com.vcsoft.demo.order.infrastructure.persistence;

import com.vcsoft.demo.order.domain.Order;
import com.vcsoft.demo.order.domain.OrderEvent;
import com.vcsoft.demo.order.domain.OrderLineItem;
import com.vcsoft.demo.order.domain.OrderRepository;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class OrderMapper implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;

    public OrderMapper(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }

    @Override
    public Order save(Order order) {
        var entity = toEntity(order);
        var saved = jpaOrderRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findById(String id) {
        return jpaOrderRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Order> findByIdempotencyKey(String idempotencyKey) {
        return jpaOrderRepository.findByIdempotencyKey(idempotencyKey).map(this::toDomain);
    }

    @Override
    public List<Order> findAll() {
        return jpaOrderRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(String id) {
        jpaOrderRepository.deleteById(id);
    }

    private OrderEntity toEntity(Order order) {
        var entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setIdempotencyKey(order.getIdempotencyKey());
        entity.setStatus(order.getStatus());
        entity.setCustomerId(order.getCustomerId());
        entity.setNotes(order.getNotes());
        entity.setTotal(order.getTotal());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());

        var items = order.getItems().stream().map(i -> {
            var itemEntity = new OrderLineItemEntity();
            itemEntity.setId(i.getId());
            itemEntity.setProductName(i.getProductName());
            itemEntity.setQuantity(i.getQuantity());
            itemEntity.setUnitPrice(i.getUnitPrice());
            itemEntity.setSubtotal(i.getSubtotal());
            itemEntity.setOrder(entity);
            return itemEntity;
        }).toList();
        entity.setItems(items);

        var events = order.getEvents().stream().map(e -> {
            var eventEntity = new OrderEventEntity();
            eventEntity.setId(e.getId());
            eventEntity.setOrderId(e.getOrderId());
            eventEntity.setType(e.getType());
            eventEntity.setOccurredAt(e.getOccurredAt());
            eventEntity.setData(e.getData());
            eventEntity.setOrder(entity);
            return eventEntity;
        }).toList();
        entity.setEvents(events);

        return entity;
    }

    private Order toDomain(OrderEntity entity) {
        var items = entity.getItems().stream()
            .map(i -> new OrderLineItem(i.getId(), i.getProductName(), i.getQuantity(), i.getUnitPrice()))
            .toList();

        var events = entity.getEvents().stream()
            .map(e -> new OrderEvent(e.getId(), e.getOrderId(), e.getType(), e.getOccurredAt(), e.getData()))
            .toList();

        return new Order(
            entity.getId(),
            entity.getIdempotencyKey(),
            entity.getStatus(),
            entity.getCustomerId(),
            entity.getNotes(),
            items,
            entity.getCreatedAt(),
            entity.getUpdatedAt(),
            events
        );
    }
}
