package com.vcsoft.demo.order.application.port.in;

import com.vcsoft.demo.order.application.dto.CreateOrderCommand;
import com.vcsoft.demo.order.application.dto.OrderResponse;

public interface CreateOrderUseCase {
    OrderResponse execute(CreateOrderCommand command);
}
