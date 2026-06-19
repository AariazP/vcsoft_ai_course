package com.vcsoft.demo.order.application.port.in;

import com.vcsoft.demo.order.application.dto.CancelOrderCommand;
import com.vcsoft.demo.order.application.dto.OrderResponse;

public interface CancelOrderUseCase {
    OrderResponse execute(CancelOrderCommand command);
}
