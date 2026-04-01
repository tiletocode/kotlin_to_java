package com.jwjang.payment.application.service;

import com.jwjang.payment.domain.model.Payment;
import com.jwjang.payment.domain.repository.PaymentRepository;
import com.jwjang.payment.infrastructure.event.PaymentCompletedEvent;
import com.jwjang.payment.infrastructure.event.PaymentEventTopics;
import com.jwjang.payment.infrastructure.event.PaymentRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * 결제 애플리케이션 서비스
 * SAGA: order-service의 결제 요청을 수신하고, 결과를 발행
 */
@Service
@Transactional
public class PaymentApplicationService {

    private static final Logger log = LoggerFactory.getLogger(PaymentApplicationService.class);

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public PaymentApplicationService(PaymentRepository paymentRepository,
                                     KafkaTemplate<String, Object> kafkaTemplate) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * 결제 요청 이벤트 처리 (Kafka Consumer)
     * 실제 환경에서는 외부 PG사 API를 호출
     */
    @KafkaListener(
        topics = PaymentEventTopics.ORDER_PAYMENT_REQUESTED,
        groupId = "${spring.kafka.consumer.group-id:payment-service-group}",
        containerFactory = "paymentRequestedFactory"
    )
    public void handlePaymentRequested(PaymentRequestedEvent event) {
        log.info("Processing payment request: orderId={}, amount={}", event.orderId(), event.amount());

        Payment payment = new Payment(event.orderId(), event.orderNumber(), event.memberId(), event.amount());
        paymentRepository.save(payment);

        // 시뮬레이션: 금액이 100만원 초과이면 실패 처리
        boolean success = event.amount().longValue() <= 1_000_000L;
        String pgTransactionId = "PG-" + UUID.randomUUID().toString().toUpperCase().substring(0, 12);

        if (success) {
            payment.approve(pgTransactionId);
        } else {
            payment.fail("결제 한도 초과");
        }

        paymentRepository.save(payment);

        PaymentCompletedEvent resultEvent = new PaymentCompletedEvent(
            event.orderId(),
            event.orderNumber(),
            payment.getId(),
            success,
            payment.getFailureReason()
        );

        kafkaTemplate.send(PaymentEventTopics.ORDER_PAYMENT_COMPLETED, event.orderNumber(), resultEvent);
        log.info("Payment {}: orderId={}", success ? "approved" : "failed", event.orderId());
    }

    /**
     * 주문 취소 이벤트 처리 (SAGA 보상 트랜잭션 - 결제 취소)
     */
    @KafkaListener(
        topics = PaymentEventTopics.ORDER_CANCELLED,
        groupId = "${spring.kafka.consumer.group-id:payment-service-group}",
        containerFactory = "mapEventFactory"
    )
    public void handleOrderCancelled(Map<String, Object> event) {
        Object orderIdObj = event.get("orderId");
        if (orderIdObj == null) return;
        long orderId = ((Number) orderIdObj).longValue();
        log.info("Processing payment cancellation for orderId={}", orderId);

        paymentRepository.findByOrderId(orderId).ifPresent(payment -> {
            try {
                payment.cancel();
                paymentRepository.save(payment);
                log.info("Payment cancelled for orderId={}", orderId);
            } catch (Exception e) {
                log.warn("Cannot cancel payment for orderId={}: {}", orderId, e.getMessage());
            }
        });
    }
}
