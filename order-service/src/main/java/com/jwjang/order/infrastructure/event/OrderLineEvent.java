package com.jwjang.order.infrastructure.event;

import java.math.BigDecimal;

/** 주문 이벤트에 포함된 주문 항목 정보 */
public record OrderLineEvent(
    Long skuId,
    String skuCode,
    int quantity,
    BigDecimal orderPrice
) {}
