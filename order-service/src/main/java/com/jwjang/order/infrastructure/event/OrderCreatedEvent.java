package com.jwjang.order.infrastructure.event;

import java.math.BigDecimal;
import java.util.List;

/** 주문 생성 이벤트 */
public record OrderCreatedEvent(
    Long orderId,
    String orderNumber,
    Long memberId,
    BigDecimal totalAmount,
    String shippingAddress,
    List<OrderLineEvent> orderLines
) {}
