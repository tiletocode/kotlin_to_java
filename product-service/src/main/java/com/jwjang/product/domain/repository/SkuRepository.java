package com.jwjang.product.domain.repository;

import com.jwjang.product.domain.model.Sku;

import java.util.List;
import java.util.Optional;

public interface SkuRepository {
    Sku save(Sku sku);
    Optional<Sku> findById(Long id);
    Optional<Sku> findBySkuCode(String skuCode);
    List<Sku> findByProductId(Long productId);
}
