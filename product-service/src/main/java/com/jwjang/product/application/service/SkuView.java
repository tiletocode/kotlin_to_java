package com.jwjang.product.application.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record SkuView(
    @JsonProperty("id") Long id,
    @JsonProperty("skuCode") String skuCode,
    @JsonProperty("optionName") String optionName,
    @JsonProperty("salesPrice") BigDecimal salesPrice,
    @JsonProperty("stockQuantity") int stockQuantity,
    @JsonProperty("productName") String productName
) {}
