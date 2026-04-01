package com.jwjang.product.application.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jwjang.product.domain.model.ProductCategory;

import java.math.BigDecimal;
import java.util.List;

public record ProductView(
    @JsonProperty("id") Long id,
    @JsonProperty("name") String name,
    @JsonProperty("description") String description,
    @JsonProperty("salesPrice") BigDecimal salesPrice,
    @JsonProperty("category") ProductCategory category,
    @JsonProperty("imageUrl") String imageUrl,
    @JsonProperty("isOnSale") boolean isOnSale,
    @JsonProperty("skus") List<SkuView> skus
) {}
