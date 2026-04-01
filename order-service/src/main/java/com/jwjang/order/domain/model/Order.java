package com.jwjang.order.domain.model;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 주문 Aggregate Root
 * 회원이 하나 이상의 주문 항목을 구매하겠다는 단일 트랜잭션
 */
@Entity
@Table(name = "orders")
@Getter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(length = 500)
    private String cancelReason;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 500)
    private String shippingAddress;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> orderLines = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Order() {}

    public Order(Long memberId, String shippingAddress) {
        this.memberId = memberId;
        this.shippingAddress = shippingAddress;
        this.orderNumber = "ORD-" + UUID.randomUUID().toString().toUpperCase().substring(0, 12);
        this.status = OrderStatus.PENDING;
        this.totalAmount = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 주문 항목 추가 */
    public void addOrderLine(OrderLine orderLine) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("PENDING 상태일 때만 주문 항목을 추가할 수 있습니다.");
        }
        orderLines.add(orderLine);
        recalculateTotalAmount();
        this.updatedAt = LocalDateTime.now();
    }

    /** 결제 완료 처리 (SAGA: 결제 서비스 성공 응답) */
    public void markAsPaid() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("PENDING 상태일 때만 결제 완료로 변경할 수 있습니다.");
        }
        this.status = OrderStatus.PAID;
        this.updatedAt = LocalDateTime.now();
    }

    /** 배송 시작 처리 (EDA: 배송 서비스 이벤트 수신) */
    public void markAsShipped() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("PAID 상태일 때만 배송 시작으로 변경할 수 있습니다.");
        }
        this.status = OrderStatus.SHIPPED;
        this.updatedAt = LocalDateTime.now();
    }

    /** 주문 취소 (SAGA 보상 트랜잭션) */
    public void cancel(String reason) {
        if (status != OrderStatus.PENDING && status != OrderStatus.PAID) {
            throw new IllegalStateException("취소 불가능한 상태입니다. 현재 상태: " + status);
        }
        this.status = OrderStatus.CANCELLED;
        this.cancelReason = reason;
        this.updatedAt = LocalDateTime.now();
    }

    private void recalculateTotalAmount() {
        this.totalAmount = orderLines.stream()
            .map(line -> line.getOrderPrice().multiply(BigDecimal.valueOf(line.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
