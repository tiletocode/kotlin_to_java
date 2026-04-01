package com.jwjang.product.infrastructure.persistence;

import com.jwjang.product.domain.model.Product;
import com.jwjang.product.domain.model.Sku;
import com.jwjang.product.domain.repository.ProductRepository;
import com.jwjang.product.domain.repository.SkuRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepositoryImpl implements ProductRepository {
    private final ProductJpaRepository jpa;
    public ProductRepositoryImpl(ProductJpaRepository jpa) { this.jpa = jpa; }

    @Override public Product save(Product product) { return jpa.save(product); }
    @Override public Optional<Product> findById(Long id) { return jpa.findById(id); }
    @Override public Page<Product> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<Product> findAllByIsOnSaleTrue(Pageable pageable) { return jpa.findAllByIsOnSaleTrue(pageable); }
}

@Repository
class SkuRepositoryImpl implements SkuRepository {
    private final SkuJpaRepository jpa;
    SkuRepositoryImpl(SkuJpaRepository jpa) { this.jpa = jpa; }

    @Override public Sku save(Sku sku) { return jpa.save(sku); }
    @Override public Optional<Sku> findById(Long id) { return jpa.findById(id); }
    @Override public Optional<Sku> findBySkuCode(String skuCode) { return jpa.findBySkuCode(skuCode); }
    @Override public List<Sku> findByProductId(Long productId) { return jpa.findByProductId(productId); }
}
