package com.jwjang.payment.infrastructure.event;

/** order-service로 보내는 결제 완료 이벤트 */
public record PaymentCompletedEvent(
    Long orderId,
    String orderNumber,
    Long paymentId,
    boolean success,
    String failureReason
) {}
