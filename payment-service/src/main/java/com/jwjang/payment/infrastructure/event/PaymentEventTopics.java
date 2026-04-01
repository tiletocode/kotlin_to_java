package com.jwjang.payment.infrastructure.event;

public final class PaymentEventTopics {
    public static final String ORDER_PAYMENT_REQUESTED = "order.payment.requested";
    public static final String ORDER_PAYMENT_COMPLETED = "order.payment.completed";
    public static final String ORDER_CANCELLED         = "order.cancelled";

    private PaymentEventTopics() {}
}
