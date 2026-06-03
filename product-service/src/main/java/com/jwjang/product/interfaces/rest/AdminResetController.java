package com.jwjang.product.interfaces.rest;

import com.jwjang.product.infrastructure.persistence.ProductJpaRepository;
import com.jwjang.product.infrastructure.persistence.SkuJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "개발 및 테스트용 데이터 초기화 API")
public class AdminResetController {

    private final SkuJpaRepository skuJpaRepository;
    private final ProductJpaRepository productJpaRepository;

    public AdminResetController(SkuJpaRepository skuJpaRepository, ProductJpaRepository productJpaRepository) {
        this.skuJpaRepository = skuJpaRepository;
        this.productJpaRepository = productJpaRepository;
    }

    @PostMapping("/reset")
    @Transactional
    public ResponseEntity<Map<String, Object>> reset() {
        long skuCount = skuJpaRepository.count();
        long productCount = productJpaRepository.count();
        skuJpaRepository.deleteAllInBatch();
        productJpaRepository.deleteAllInBatch();
        return ResponseEntity.ok(Map.of(
            "service", "product-service",
            "deletedSkus", skuCount,
            "deletedProducts", productCount
        ));
    }
}
