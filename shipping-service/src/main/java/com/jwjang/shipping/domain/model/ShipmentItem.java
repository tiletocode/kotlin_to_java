package com.jwjang.shipping.domain.model;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "shipment_items")
@Getter
public class ShipmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(nullable = false)
    private Long skuId;

    @Column(nullable = false, length = 100)
    private String skuCode;

    @Column(nullable = false, length = 255)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    protected ShipmentItem() {}

    public ShipmentItem(Shipment shipment, Long skuId, String skuCode, String productName, int quantity) {
        this.shipment = shipment;
        this.skuId = skuId;
        this.skuCode = skuCode;
        this.productName = productName;
        this.quantity = quantity;
    }
}
