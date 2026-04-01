package com.jwjang.shipping.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "shipments")
@Getter
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 50)
    private String orderNumber;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, length = 500)
    private String shippingAddress;

    @Column(unique = true, length = 100)
    private String trackingNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShipmentStatus status;

    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentItem> shipmentItems = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Shipment() {}

    public Shipment(Long orderId, String orderNumber, Long memberId, String shippingAddress) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.memberId = memberId;
        this.shippingAddress = shippingAddress;
        this.trackingNumber = "TRK-" + UUID.randomUUID().toString().toUpperCase().substring(0, 10);
        this.status = ShipmentStatus.PREPARING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 배송 시작 */
    public void startShipping() {
        if (status != ShipmentStatus.PREPARING) {
            throw new IllegalStateException("준비 중 상태일 때만 배송을 시작할 수 있습니다.");
        }
        this.status = ShipmentStatus.IN_TRANSIT;
        this.updatedAt = LocalDateTime.now();
    }

    /** 배송 완료 */
    public void complete() {
        if (status != ShipmentStatus.IN_TRANSIT) {
            throw new IllegalStateException("배송 중 상태일 때만 완료 처리할 수 있습니다.");
        }
        this.status = ShipmentStatus.DELIVERED;
        this.updatedAt = LocalDateTime.now();
    }

    /** 배송 취소 */
    public void cancel() {
        if (status != ShipmentStatus.PREPARING) {
            throw new IllegalStateException("준비 중 상태일 때만 취소할 수 있습니다.");
        }
        this.status = ShipmentStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(ShipmentItem item) {
        shipmentItems.add(item);
    }
}
