package com.jwjang.order.infrastructure.event;

/** Kafka 이벤트 토픽 정의 */
public final class OrderEventTopics {
    public static final String ORDER_CREATED = "order.created";
    public static final String ORDER_PAYMENT_REQUESTED = "order.payment.requested";
    public static final String ORDER_PAYMENT_COMPLETED = "order.payment.completed";
    public static final String ORDER_PAYMENT_FAILED = "order.payment.failed";
    public static final String ORDER_CANCELLED = "order.cancelled";
    public static final String SHIPMENT_STARTED = "shipment.started";

    private OrderEventTopics() {}
}
