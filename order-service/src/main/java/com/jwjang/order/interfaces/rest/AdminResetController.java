package com.jwjang.order.interfaces.rest;

import com.jwjang.order.infrastructure.persistence.OrderJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "개발 및 테스트용 데이터 초기화 API")
public class AdminResetController {

    private final OrderJpaRepository orderJpaRepository;

    public AdminResetController(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> reset() {
        long count = orderJpaRepository.count();
        orderJpaRepository.deleteAll();
        return ResponseEntity.ok(Map.of("service", "order-service", "deleted", count));
    }
}
