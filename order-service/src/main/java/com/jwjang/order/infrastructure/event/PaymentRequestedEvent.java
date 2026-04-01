package com.jwjang.order.infrastructure.event;

import java.math.BigDecimal;

/** 결제 요청 이벤트 (SAGA: order -> payment) */
public record PaymentRequestedEvent(
    Long orderId,
    String orderNumber,
    Long memberId,
    BigDecimal amount
) {}
