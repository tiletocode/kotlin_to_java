package com.jwjang.shipping.infrastructure.event;

/** order.payment.completed에서 받는 이벤트 */
public record PaymentCompletedEvent(
    Long orderId,
    String orderNumber,
    Long paymentId,
    boolean success,
    String failureReason
) {}
