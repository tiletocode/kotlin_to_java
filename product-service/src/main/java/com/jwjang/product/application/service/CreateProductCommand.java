package com.jwjang.product.application.service;

import com.jwjang.product.domain.model.ProductCategory;
import java.math.BigDecimal;

public record CreateProductCommand(String name, String description, BigDecimal salesPrice, ProductCategory category, String imageUrl) {}
