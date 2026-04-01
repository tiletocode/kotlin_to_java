package com.jwjang.order.infrastructure.event;

import com.jwjang.order.domain.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kafka 이벤트 리스너 - SAGA 패턴에서 결제 결과 수신
 */
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderEventListener(OrderRepository orderRepository, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    /** 결제 완료/실패 이벤트 수신 (SAGA Choreography) */
    @KafkaListener(
        topics = OrderEventTopics.ORDER_PAYMENT_COMPLETED,
        groupId = "${spring.kafka.consumer.group-id:order-service-group}",
        containerFactory = "paymentCompletedFactory"
    )
    @Transactional
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        log.info("Received PaymentCompletedEvent: orderId={}, success={}", event.orderId(), event.success());

        var order = orderRepository.findById(event.orderId()).orElse(null);
        if (order == null) {
            log.warn("Order not found: orderId={}", event.orderId());
            return;
        }

        if (event.success()) {
            order.markAsPaid();
            orderRepository.save(order);
            log.info("Order marked as PAID: orderNumber={}", order.getOrderNumber());
        } else {
            String reason = event.failureReason() != null ? event.failureReason() : "결제 실패";
            order.cancel(reason);
            orderRepository.save(order);
            orderEventPublisher.publishOrderCancelled(order.getId(), order.getOrderNumber());
            log.warn("Order cancelled due to payment failure: orderNumber={}, reason={}", order.getOrderNumber(), reason);
        }
    }
}
