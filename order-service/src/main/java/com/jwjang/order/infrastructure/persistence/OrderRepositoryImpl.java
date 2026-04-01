package com.jwjang.order.infrastructure.persistence;

import com.jwjang.order.domain.model.Order;
import com.jwjang.order.domain.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository jpa;

    public OrderRepositoryImpl(OrderJpaRepository jpa) { this.jpa = jpa; }

    @Override public Order save(Order order) { return jpa.save(order); }
    @Override public Optional<Order> findById(Long id) { return jpa.findById(id); }
    @Override public Optional<Order> findByOrderNumber(String orderNumber) { return jpa.findByOrderNumber(orderNumber); }
    @Override public Page<Order> findByMemberId(Long memberId, Pageable pageable) { return jpa.findByMemberId(memberId, pageable); }
}
