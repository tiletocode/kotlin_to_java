package com.jwjang.payment.domain.repository;

import com.jwjang.payment.domain.model.Payment;
import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findById(Long id);
    Optional<Payment> findByOrderId(Long orderId);
    Optional<Payment> findByOrderNumber(String orderNumber);
}
