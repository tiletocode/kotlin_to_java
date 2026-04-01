package com.jwjang.shipping.domain.repository;

import com.jwjang.shipping.domain.model.Shipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ShipmentRepository {
    Shipment save(Shipment shipment);
    Optional<Shipment> findById(Long id);
    Optional<Shipment> findByOrderId(Long orderId);
    Optional<Shipment> findByOrderNumber(String orderNumber);
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    Page<Shipment> findByMemberId(Long memberId, Pageable pageable);
}
