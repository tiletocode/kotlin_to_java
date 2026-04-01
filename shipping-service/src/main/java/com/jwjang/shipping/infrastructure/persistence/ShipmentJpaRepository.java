package com.jwjang.shipping.infrastructure.persistence;

import com.jwjang.shipping.domain.model.Shipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentJpaRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByOrderId(Long orderId);
    Optional<Shipment> findByOrderNumber(String orderNumber);
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    Page<Shipment> findByMemberId(Long memberId, Pageable pageable);
}
