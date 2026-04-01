package com.jwjang.order.application.service;

import com.jwjang.order.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderView(
    Long id,
    String orderNumber,
    Long memberId,
    OrderStatus status,
    String cancelReason,
    BigDecimal totalAmount,
    String shippingAddress,
    List<OrderLineView> orderLines,
    LocalDateTime createdAt
) {}
