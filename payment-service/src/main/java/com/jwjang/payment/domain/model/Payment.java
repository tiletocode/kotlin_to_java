package com.jwjang.payment.domain.model;

import jakarta.persistence.*;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 50)
    private String orderNumber;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(length = 500)
    private String failureReason;

    @Column(length = 200)
    private String pgTransactionId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Payment() {}

    public Payment(Long orderId, String orderNumber, Long memberId, BigDecimal amount) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.memberId = memberId;
        this.amount = amount;
        this.status = PaymentStatus.REQUESTED;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /** 결제 승인 */
    public void approve(String pgTransactionId) {
        if (status != PaymentStatus.REQUESTED) {
            throw new IllegalStateException("요청 상태에서만 승인할 수 있습니다.");
        }
        this.status = PaymentStatus.APPROVED;
        this.pgTransactionId = pgTransactionId;
        this.updatedAt = LocalDateTime.now();
    }

    /** 결제 실패 */
    public void fail(String reason) {
        if (status != PaymentStatus.REQUESTED) {
            throw new IllegalStateException("요청 상태에서만 실패 처리할 수 있습니다.");
        }
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
        this.updatedAt = LocalDateTime.now();
    }

    /** 결제 취소 (보상 트랜잭션) */
    public void cancel() {
        if (status != PaymentStatus.APPROVED) {
            throw new IllegalStateException("승인 상태에서만 취소할 수 있습니다.");
        }
        this.status = PaymentStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
}
