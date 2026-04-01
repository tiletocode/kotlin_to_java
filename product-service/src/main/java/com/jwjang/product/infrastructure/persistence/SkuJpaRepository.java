package com.jwjang.product.infrastructure.persistence;

import com.jwjang.product.domain.model.Sku;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkuJpaRepository extends JpaRepository<Sku, Long> {
    Optional<Sku> findBySkuCode(String skuCode);
    List<Sku> findByProductId(Long productId);
}
