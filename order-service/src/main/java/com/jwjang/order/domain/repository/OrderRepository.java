package com.jwjang.order.domain.repository;

import com.jwjang.order.domain.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
    Optional<Order> findByOrderNumber(String orderNumber);
    Page<Order> findByMemberId(Long memberId, Pageable pageable);
}
