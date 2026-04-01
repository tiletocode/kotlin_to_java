package com.jwjang.product.interfaces.rest;

import com.jwjang.product.application.service.*;
import com.jwjang.product.domain.model.ProductCategory;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "상품 조회, SKU 관리, 재고 차감 API")
public class ProductController {

    private final ProductApplicationService productApplicationService;

    public ProductController(ProductApplicationService productApplicationService) {
        this.productApplicationService = productApplicationService;
    }

    /** 상품 목록 조회 (판매 중인 상품) */
    @GetMapping
    public ResponseEntity<Page<ProductView>> getProducts(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(productApplicationService.getOnSaleProducts(pageable));
    }

    /** 상품 상세 조회 */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductView> getProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(productApplicationService.getProduct(productId));
    }

    /** 상품 등록 */
    @PostMapping
    public ResponseEntity<ProductView> createProduct(@RequestBody CreateProductRequest request) {
        CreateProductCommand command = new CreateProductCommand(
            request.name(), request.description(), request.salesPrice(), request.category(), request.imageUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(productApplicationService.createProduct(command));
    }

    /** SKU 추가 */
    @PostMapping("/{productId}/skus")
    public ResponseEntity<SkuView> addSku(@PathVariable Long productId, @RequestBody AddSkuRequest request) {
        AddSkuCommand command = new AddSkuCommand(
            productId, request.skuCode(), request.optionName(), request.salesPrice(), request.initialStock());
        return ResponseEntity.status(HttpStatus.CREATED).body(productApplicationService.addSku(command));
    }

    /** SKU 재고 조회 */
    @GetMapping("/skus/{skuId}")
    public ResponseEntity<SkuView> getSku(@PathVariable Long skuId) {
        return ResponseEntity.ok(productApplicationService.getSku(skuId));
    }

    /** 재고 차감 (내부 서비스 호출용) */
    @PostMapping("/skus/{skuId}/deduct")
    public ResponseEntity<Void> deductStock(@PathVariable Long skuId, @RequestBody StockRequest request) {
        productApplicationService.deductStock(new DeductStockCommand(skuId, request.quantity()));
        return ResponseEntity.ok().build();
    }

    /** 재고 복구 (SAGA 보상 트랜잭션) */
    @PostMapping("/skus/{skuId}/restore")
    public ResponseEntity<Void> restoreStock(@PathVariable Long skuId, @RequestBody StockRequest request) {
        productApplicationService.restoreStock(new RestoreStockCommand(skuId, request.quantity()));
        return ResponseEntity.ok().build();
    }

    // --- Request DTOs ---
    record CreateProductRequest(String name, String description, BigDecimal salesPrice,
                                 ProductCategory category, String imageUrl) {}
    record AddSkuRequest(String skuCode, String optionName, BigDecimal salesPrice, int initialStock) {}
    record StockRequest(int quantity) {}
}
