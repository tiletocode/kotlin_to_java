package com.jwjang.shipping.domain.model;

public enum ShipmentStatus {
    /** 배송 준비 중 */
    PREPARING,
    /** 배송 중 */
    IN_TRANSIT,
    /** 배송 완료 */
    DELIVERED,
    /** 배송 취소 */
    CANCELLED
}
