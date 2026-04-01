package com.jwjang.product.application.service;

import java.math.BigDecimal;

public record AddSkuCommand(Long productId, String skuCode, String optionName, BigDecimal salesPrice, int initialStock) {}
