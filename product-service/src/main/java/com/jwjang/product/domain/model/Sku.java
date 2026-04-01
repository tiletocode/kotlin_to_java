package com.jwjang.product.domain.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * SKU (Stock Keeping Unit) - 재고 관리를 위한 최소 단위
 * 상품과 1:N 관계 (예: '나이키 티셔츠' 상품의 'S/Blue' SKU)
 */
@Entity
@Table(name = "skus")
@Getter
public class Sku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true, length = 100)
    private String skuCode;

    @Column(nullable = false, length = 255)
    private String optionName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal salesPrice;

    @Column(nullable = false)
    private int stockQuantity;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Sku() {}

    public Sku(Product product, String skuCode, String optionName, BigDecimal salesPrice, int stockQuantity) {
        this.product = product;
        this.skuCode = skuCode;
        this.optionName = optionName;
        this.salesPrice = salesPrice;
        this.stockQuantity = stockQuantity;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 재고 입고 */
    public void addStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("입고 수량은 0보다 커야 합니다.");
        this.stockQuantity += quantity;
        this.updatedAt = LocalDateTime.now();
    }

    /** 재고 차감 (주문 발생 시) */
    public void deductStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("차감 수량은 0보다 커야 합니다.");
        if (this.stockQuantity < quantity) {
            throw new IllegalStateException("재고가 부족합니다. 요청=" + quantity + ", 현재=" + this.stockQuantity);
        }
        this.stockQuantity -= quantity;
        this.updatedAt = LocalDateTime.now();
    }

    /** 재고 복구 (주문 취소 시) */
    public void restoreStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("복구 수량은 0보다 커야 합니다.");
        this.stockQuantity += quantity;
        this.updatedAt = LocalDateTime.now();
    }
}
