package com.jwjang.shipping.infrastructure.persistence;

import com.jwjang.shipping.domain.model.Shipment;
import com.jwjang.shipping.domain.repository.ShipmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ShipmentRepositoryImpl implements ShipmentRepository {

    private final ShipmentJpaRepository jpa;

    public ShipmentRepositoryImpl(ShipmentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Shipment save(Shipment shipment) {
        return jpa.save(shipment);
    }

    @Override
    public Optional<Shipment> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Shipment> findByOrderId(Long orderId) {
        return jpa.findByOrderId(orderId);
    }

    @Override
    public Optional<Shipment> findByOrderNumber(String orderNumber) {
        return jpa.findByOrderNumber(orderNumber);
    }

    @Override
    public Optional<Shipment> findByTrackingNumber(String trackingNumber) {
        return jpa.findByTrackingNumber(trackingNumber);
    }

    @Override
    public Page<Shipment> findByMemberId(Long memberId, Pageable pageable) {
        return jpa.findByMemberId(memberId, pageable);
    }
}
