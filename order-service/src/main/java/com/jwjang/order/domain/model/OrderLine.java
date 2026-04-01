package com.jwjang.order.domain.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * 주문 항목 (Order Line Entity)
 * 주문에 포함된 개별 SKU와 수량, 주문 당시의 '주문 가격'을 스냅샷으로 기록
 */
@Entity
@Table(name = "order_lines")
@Getter
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private Long skuId;

    @Column(nullable = false, length = 100)
    private String skuCode;

    @Column(nullable = false, length = 255)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    /** 주문 가격: 주문 시점의 판매가 스냅샷 (불변) */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal orderPrice;

    protected OrderLine() {}

    public OrderLine(Order order, Long skuId, String skuCode, String productName, int quantity, BigDecimal orderPrice) {
        this.order = order;
        this.skuId = skuId;
        this.skuCode = skuCode;
        this.productName = productName;
        this.quantity = quantity;
        this.orderPrice = orderPrice;
    }
}
