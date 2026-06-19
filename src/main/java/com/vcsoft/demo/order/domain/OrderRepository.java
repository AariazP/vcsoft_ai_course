package com.vcsoft.demo.order.domain;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String id);
    Optional<Order> findByIdempotencyKey(String idempotencyKey);
    List<Order> findAll();
    void deleteById(String id);
}
