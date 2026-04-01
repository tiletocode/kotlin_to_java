package com.jwjang.shipping.application.service;

import com.jwjang.shipping.domain.model.Shipment;
import com.jwjang.shipping.domain.repository.ShipmentRepository;
import com.jwjang.shipping.infrastructure.event.PaymentCompletedEvent;
import com.jwjang.shipping.infrastructure.event.ShippingEventTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 배송 애플리케이션 서비스
 * EDA: 결제 완료 이벤트를 구독하여 배송 프로세스 시작
 */
@Service
@Transactional
public class ShippingApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ShippingApplicationService.class);

    private final ShipmentRepository shipmentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ShippingApplicationService(ShipmentRepository shipmentRepository,
                                      KafkaTemplate<String, Object> kafkaTemplate) {
        this.shipmentRepository = shipmentRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * 결제 완료 이벤트 수신 → 배송 생성 (EDA)
     */
    @KafkaListener(
        topics = ShippingEventTopics.ORDER_PAYMENT_COMPLETED,
        groupId = "${spring.kafka.consumer.group-id:shipping-service-group}",
        containerFactory = "paymentCompletedFactory"
    )
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        if (!event.success()) {
            log.info("Payment failed for orderId={}, skipping shipment creation", event.orderId());
            return;
        }

        log.info("Creating shipment for orderId={}", event.orderId());

        Shipment shipment = new Shipment(
            event.orderId(),
            event.orderNumber(),
            0L,  // 실제 구현 시 OrderCreatedEvent에서 memberId 획득
            "이벤트에서 주소 획득 필요"
        );
        shipmentRepository.save(shipment);

        kafkaTemplate.send(ShippingEventTopics.SHIPMENT_STARTED, event.orderNumber(), Map.of(
            "orderId", event.orderId(),
            "orderNumber", event.orderNumber(),
            "shipmentId", shipment.getId(),
            "trackingNumber", shipment.getTrackingNumber()
        ));

        log.info("Shipment created: trackingNumber={}, orderId={}", shipment.getTrackingNumber(), event.orderId());
    }

    /**
     * 주문 취소 이벤트 수신 → 배송 취소
     */
    @KafkaListener(
        topics = ShippingEventTopics.ORDER_CANCELLED,
        groupId = "${spring.kafka.consumer.group-id:shipping-service-group}",
        containerFactory = "mapEventFactory"
    )
    public void handleOrderCancelled(Map<String, Object> event) {
        Object orderIdObj = event.get("orderId");
        if (orderIdObj == null) return;
        long orderId = ((Number) orderIdObj).longValue();
        log.info("Processing shipment cancellation for orderId={}", orderId);

        shipmentRepository.findByOrderId(orderId).ifPresent(shipment -> {
            try {
                shipment.cancel();
                shipmentRepository.save(shipment);
                log.info("Shipment cancelled for orderId={}", orderId);
            } catch (Exception e) {
                log.warn("Cannot cancel shipment for orderId={}: {}", orderId, e.getMessage());
            }
        });
    }

    @Transactional(readOnly = true)
    public ShipmentView getShipmentByTracking(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
            .orElseThrow(() -> new RuntimeException("배송 정보를 찾을 수 없습니다. trackingNumber=" + trackingNumber));
        return toView(shipment);
    }

    @Transactional(readOnly = true)
    public ShipmentView getShipmentByOrderNumber(String orderNumber) {
        Shipment shipment = shipmentRepository.findByOrderNumber(orderNumber)
            .orElseThrow(() -> new RuntimeException("배송 정보를 찾을 수 없습니다. orderNumber=" + orderNumber));
        return toView(shipment);
    }

    @Transactional(readOnly = true)
    public Page<ShipmentView> getShipmentsByMember(Long memberId, Pageable pageable) {
        return shipmentRepository.findByMemberId(memberId, pageable).map(this::toView);
    }

    private ShipmentView toView(Shipment s) {
        return new ShipmentView(
            s.getId(), s.getOrderId(), s.getOrderNumber(),
            s.getTrackingNumber(), s.getStatus(),
            s.getShippingAddress(), s.getCreatedAt()
        );
    }
}
