package com.jwjang.order.application.service;

import java.math.BigDecimal;

public record OrderLineView(Long id, Long skuId, String skuCode, String productName, int quantity, BigDecimal orderPrice) {}
