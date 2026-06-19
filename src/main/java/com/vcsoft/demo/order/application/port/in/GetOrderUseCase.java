package com.vcsoft.demo.order.application.port.in;

import com.vcsoft.demo.order.application.dto.OrderResponse;
import java.util.List;

public interface GetOrderUseCase {
    OrderResponse findById(String id);
    List<OrderResponse> findAll();
}
