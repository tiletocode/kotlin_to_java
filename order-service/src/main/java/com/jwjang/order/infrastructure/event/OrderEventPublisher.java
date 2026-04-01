package com.jwjang.order.infrastructure.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/** 주문 이벤트 Kafka 발행자 */
@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing OrderCreatedEvent: orderNumber={}", event.orderNumber());
        kafkaTemplate.send(OrderEventTopics.ORDER_CREATED, event.orderNumber(), event);
    }

    public void publishPaymentRequested(PaymentRequestedEvent event) {
        log.info("Publishing PaymentRequestedEvent: orderNumber={}", event.orderNumber());
        kafkaTemplate.send(OrderEventTopics.ORDER_PAYMENT_REQUESTED, event.orderNumber(), event);
    }

    public void publishOrderCancelled(Long orderId, String orderNumber) {
        log.info("Publishing OrderCancelledEvent: orderNumber={}", orderNumber);
        kafkaTemplate.send(OrderEventTopics.ORDER_CANCELLED, orderNumber,
            Map.of("orderId", orderId, "orderNumber", orderNumber));
    }
}
