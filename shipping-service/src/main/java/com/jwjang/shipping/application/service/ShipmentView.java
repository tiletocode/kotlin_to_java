package com.jwjang.shipping.application.service;

import com.jwjang.shipping.domain.model.ShipmentStatus;

import java.time.LocalDateTime;

public record ShipmentView(
    Long id,
    Long orderId,
    String orderNumber,
    String trackingNumber,
    ShipmentStatus status,
    String shippingAddress,
    LocalDateTime createdAt
) {}
