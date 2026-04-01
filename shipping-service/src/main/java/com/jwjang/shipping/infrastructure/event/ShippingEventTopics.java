package com.jwjang.shipping.infrastructure.event;

public final class ShippingEventTopics {
    public static final String ORDER_PAYMENT_COMPLETED = "order.payment.completed";
    public static final String ORDER_CANCELLED         = "order.cancelled";
    public static final String SHIPMENT_STARTED        = "shipment.started";

    private ShippingEventTopics() {}
}
