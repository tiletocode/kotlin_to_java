package com.jwjang.product.application.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jwjang.product.domain.exception.ProductNotFoundException;
import com.jwjang.product.domain.exception.SkuNotFoundException;
import com.jwjang.product.domain.model.Product;
import com.jwjang.product.domain.model.ProductCategory;
import com.jwjang.product.domain.model.Sku;
import com.jwjang.product.domain.repository.ProductRepository;
import com.jwjang.product.domain.repository.SkuRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 상품 애플리케이션 서비스 (CQRS 패턴 적용)
 * - Command: 상품 생성, SKU 추가, 재고 차감/복구
 * - Query: 상품 조회 (Redis 캐싱)
 */
@Service
@Transactional
public class ProductApplicationService {

    private final ProductRepository productRepository;
    private final SkuRepository skuRepository;

    public ProductApplicationService(ProductRepository productRepository, SkuRepository skuRepository) {
        this.productRepository = productRepository;
        this.skuRepository = skuRepository;
    }

    // ======================== Commands ========================

    @CacheEvict(cacheNames = "products", allEntries = true)
    public ProductView createProduct(CreateProductCommand command) {
        Product product = new Product(command.name(), command.description(), command.salesPrice(),
                                      command.category(), command.imageUrl());
        return toView(productRepository.save(product));
    }

    @CacheEvict(cacheNames = {"products", "product"}, key = "#command.productId()")
    public SkuView addSku(AddSkuCommand command) {
        Product product = productRepository.findById(command.productId())
            .orElseThrow(() -> new ProductNotFoundException(command.productId()));
        Sku sku = new Sku(product, command.skuCode(), command.optionName(),
                          command.salesPrice(), command.initialStock());
        product.addSku(sku);
        return toView(skuRepository.save(sku));
    }

    @CacheEvict(cacheNames = "sku", key = "#command.skuId()")
    public void deductStock(DeductStockCommand command) {
        Sku sku = skuRepository.findById(command.skuId())
            .orElseThrow(() -> new SkuNotFoundException(command.skuId()));
        sku.deductStock(command.quantity());
        skuRepository.save(sku);
    }

    @CacheEvict(cacheNames = "sku", key = "#command.skuId()")
    public void restoreStock(RestoreStockCommand command) {
        Sku sku = skuRepository.findById(command.skuId())
            .orElseThrow(() -> new SkuNotFoundException(command.skuId()));
        sku.restoreStock(command.quantity());
        skuRepository.save(sku);
    }

    // ======================== Queries ========================

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "product", key = "#productId")
    public ProductView getProduct(Long productId) {
        return toView(productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId)));
    }

    @Transactional(readOnly = true)
    public Page<ProductView> getOnSaleProducts(Pageable pageable) {
        return productRepository.findAllByIsOnSaleTrue(pageable).map(this::toView);
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "sku", key = "#skuId")
    public SkuView getSku(Long skuId) {
        return toView(skuRepository.findById(skuId)
            .orElseThrow(() -> new SkuNotFoundException(skuId)));
    }

    // ======================== Helpers ========================

    private ProductView toView(Product p) {
        List<SkuView> skuViews = p.getSkus().stream().map(this::toView).toList();
        return new ProductView(p.getId(), p.getName(), p.getDescription(), p.getSalesPrice(),
                               p.getCategory(), p.getImageUrl(), p.isOnSale(), skuViews);
    }

    private SkuView toView(Sku s) {
        return new SkuView(s.getId(), s.getSkuCode(), s.getOptionName(), s.getSalesPrice(),
                           s.getStockQuantity(), s.getProduct().getName());
    }
}
