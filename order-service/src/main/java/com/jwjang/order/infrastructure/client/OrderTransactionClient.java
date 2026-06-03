package com.jwjang.order.infrastructure.client;

import com.jwjang.order.application.service.CreateOrderCommand;
public interface OrderTransactionClient {

    void submitOrderAsync(CreateOrderCommand command, String correlationId);
}