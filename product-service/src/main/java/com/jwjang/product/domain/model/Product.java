package com.jwjang.product.domain.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 상품 Aggregate Root
 * 고객에게 '전시'되고 판매되는 대상
 */
@Entity
@Table(name = "products")
@Getter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal salesPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductCategory category;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private boolean isOnSale;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Sku> skus = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Product() {}

    public Product(String name, String description, BigDecimal salesPrice, ProductCategory category, String imageUrl) {
        this.name = name;
        this.description = description;
        this.salesPrice = salesPrice;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isOnSale = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 상품 정보 수정 */
    public void updateInfo(String name, String description, BigDecimal salesPrice) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("상품명은 공백일 수 없습니다.");
        if (salesPrice.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("판매가격은 0보다 커야 합니다.");
        this.name = name;
        this.description = description;
        this.salesPrice = salesPrice;
        this.updatedAt = LocalDateTime.now();
    }

    /** SKU 추가 */
    public void addSku(Sku sku) {
        skus.add(sku);
        this.updatedAt = LocalDateTime.now();
    }

    /** 판매 중지 */
    public void discontinue() {
        this.isOnSale = false;
        this.updatedAt = LocalDateTime.now();
    }
}
