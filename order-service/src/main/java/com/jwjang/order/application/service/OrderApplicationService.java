package com.jwjang.order.application.service;

import com.jwjang.order.domain.exception.OrderNotFoundException;
import com.jwjang.order.domain.model.Order;
import com.jwjang.order.domain.model.OrderLine;
import com.jwjang.order.domain.model.OrderStatus;
import com.jwjang.order.domain.repository.OrderRepository;
import com.jwjang.order.infrastructure.client.ProductServiceClient;
import com.jwjang.order.infrastructure.client.SkuResponse;
import com.jwjang.order.infrastructure.client.StockCommandClient;
import com.jwjang.order.infrastructure.event.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 주문 애플리케이션 서비스
 * SAGA Choreography 패턴의 오케스트레이터 역할
 */
@Service
@Transactional
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final StockCommandClient stockCommandClient;
    private final OrderEventPublisher orderEventPublisher;
    private final JdbcTemplate jdbcTemplate;

    @Value("${service.order.test.order-create-db-delay-seconds:0}")
    private int orderCreateDbDelaySeconds;

    public OrderApplicationService(OrderRepository orderRepository,
                                   ProductServiceClient productServiceClient,
                                   StockCommandClient stockCommandClient,
                                   OrderEventPublisher orderEventPublisher,
                                   JdbcTemplate jdbcTemplate) {
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
        this.stockCommandClient = stockCommandClient;
        this.orderEventPublisher = orderEventPublisher;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 주문 생성 (SAGA 시작점)
     * 1. 재고 확인 및 차감 (Feign: product-service)
     * 2. 주문 저장
     * 3. 결제 요청 이벤트 발행 (Kafka -> payment-service)
     */
    public OrderView createOrder(CreateOrderCommand command) {
        if (orderCreateDbDelaySeconds > 0) {
            // 테스트 목적: 주문 생성 시 DB 레벨에서 의도적으로 지연을 발생시킨다.
            jdbcTemplate.execute("SELECT pg_sleep(" + orderCreateDbDelaySeconds + ")");
        }

        Order order = new Order(command.memberId(), command.shippingAddress());
        Order savedOrder = orderRepository.save(order);

        List<OrderLineEvent> orderLineEvents = new ArrayList<>();
        List<long[]> deductedSkus = new ArrayList<>(); // [skuId, qty]

        try {
            for (OrderLineRequest lineRequest : command.orderLineRequests()) {
                SkuResponse skuInfo = productServiceClient.getSku(lineRequest.skuId());
                stockCommandClient.deductStock(lineRequest.skuId(), lineRequest.quantity());
                deductedSkus.add(new long[]{lineRequest.skuId(), lineRequest.quantity()});

                String productName = skuInfo.productName() != null ? skuInfo.productName() : skuInfo.optionName();
                BigDecimal orderPrice = skuInfo.salesPrice() != null ? skuInfo.salesPrice() : BigDecimal.ZERO;

                OrderLine orderLine = new OrderLine(savedOrder, lineRequest.skuId(), skuInfo.skuCode(),
                                                    productName, lineRequest.quantity(), orderPrice);
                savedOrder.addOrderLine(orderLine);

                orderLineEvents.add(new OrderLineEvent(lineRequest.skuId(), skuInfo.skuCode(),
                                                        lineRequest.quantity(), orderPrice));
            }
        } catch (Exception e) {
            // 보상 트랜잭션: 차감된 재고 복구
            for (long[] pair : deductedSkus) {
                try {
                    stockCommandClient.restoreStock(pair[0], (int) pair[1]);
                } catch (Exception ignored) {}
            }
            throw e;
        }

        orderRepository.save(savedOrder);

        // SAGA: 결제 요청 이벤트 발행
        orderEventPublisher.publishPaymentRequested(new PaymentRequestedEvent(
            savedOrder.getId(), savedOrder.getOrderNumber(), savedOrder.getMemberId(), savedOrder.getTotalAmount()
        ));

        return toView(savedOrder);
    }

    /** 주문 조회 */
    @Transactional(readOnly = true)
    public OrderView getOrder(Long orderId) {
        return toView(orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId)));
    }

    /** 회원 주문 목록 조회 */
    @Transactional(readOnly = true)
    public Page<OrderView> getOrdersByMember(Long memberId, Pageable pageable) {
        return orderRepository.findByMemberId(memberId, pageable).map(this::toView);
    }

    /** 주문 취소 */
    public OrderView cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        order.cancel("사용자 직접 취소");
        orderRepository.save(order);

        // 재고 복구
        for (var line : order.getOrderLines()) {
            try {
                stockCommandClient.restoreStock(line.getSkuId(), line.getQuantity());
            } catch (Exception ignored) {}
        }

        orderEventPublisher.publishOrderCancelled(orderId, order.getOrderNumber());
        return toView(order);
    }

    private OrderView toView(Order order) {
        List<OrderLineView> lineViews = order.getOrderLines().stream()
            .map(l -> new OrderLineView(l.getId(), l.getSkuId(), l.getSkuCode(),
                                        l.getProductName(), l.getQuantity(), l.getOrderPrice()))
            .toList();
        return new OrderView(order.getId(), order.getOrderNumber(), order.getMemberId(), order.getStatus(),
                              order.getCancelReason(), order.getTotalAmount(), order.getShippingAddress(),
                              lineViews, order.getCreatedAt());
    }
}
