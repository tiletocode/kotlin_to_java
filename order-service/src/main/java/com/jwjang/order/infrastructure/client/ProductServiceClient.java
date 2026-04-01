package com.jwjang.order.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Product Service Feign Client
 */
@FeignClient(name = "product-service", url = "${service.product.url:}")
public interface ProductServiceClient {

    @GetMapping("/api/v1/products/skus/{skuId}")
    SkuResponse getSku(@PathVariable Long skuId);

    @PostMapping("/api/v1/products/skus/{skuId}/deduct")
    ResponseEntity<Void> deductStock(@PathVariable Long skuId, @RequestBody StockRequest request);

    @PostMapping("/api/v1/products/skus/{skuId}/restore")
    ResponseEntity<Void> restoreStock(@PathVariable Long skuId, @RequestBody StockRequest request);
}
