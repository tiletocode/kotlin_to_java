package com.jwjang.order.infrastructure.event;

/** 결제 완료 이벤트 (SAGA: payment -> order) */
public record PaymentCompletedEvent(
    Long orderId,
    String orderNumber,
    Long paymentId,
    boolean success,
    String failureReason
) {}
