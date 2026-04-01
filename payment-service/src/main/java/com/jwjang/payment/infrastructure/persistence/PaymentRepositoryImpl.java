package com.jwjang.payment.infrastructure.persistence;

import com.jwjang.payment.domain.model.Payment;
import com.jwjang.payment.domain.repository.PaymentRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PaymentJpaRepository jpa;

    public PaymentRepositoryImpl(PaymentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Payment save(Payment payment) {
        return jpa.save(payment);
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        return jpa.findByOrderId(orderId);
    }

    @Override
    public Optional<Payment> findByOrderNumber(String orderNumber) {
        return jpa.findByOrderNumber(orderNumber);
    }
}
