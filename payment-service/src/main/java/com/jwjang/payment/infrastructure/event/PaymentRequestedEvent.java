package com.jwjang.payment.infrastructure.event;

import java.math.BigDecimal;

/** order-service에서 받는 결제 요청 이벤트 */
public record PaymentRequestedEvent(
    Long orderId,
    String orderNumber,
    Long memberId,
    BigDecimal amount
) {}
