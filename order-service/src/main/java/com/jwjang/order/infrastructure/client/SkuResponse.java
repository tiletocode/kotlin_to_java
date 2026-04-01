package com.jwjang.order.infrastructure.client;

import java.math.BigDecimal;

public record SkuResponse(
    Long id,
    String skuCode,
    String optionName,
    int stockQuantity,
    BigDecimal salesPrice,
    String productName
) {}
