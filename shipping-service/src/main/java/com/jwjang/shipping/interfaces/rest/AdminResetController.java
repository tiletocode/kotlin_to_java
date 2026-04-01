package com.jwjang.shipping.interfaces.rest;

import com.jwjang.shipping.infrastructure.persistence.ShipmentJpaRepository;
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

    private final ShipmentJpaRepository shipmentJpaRepository;

    public AdminResetController(ShipmentJpaRepository shipmentJpaRepository) {
        this.shipmentJpaRepository = shipmentJpaRepository;
    }

    @PostMapping("/reset")
    @Transactional
    public ResponseEntity<Map<String, Object>> reset() {
        long count = shipmentJpaRepository.count();
        shipmentJpaRepository.deleteAll();
        return ResponseEntity.ok(Map.of("service", "shipping-service", "deleted", count));
    }
}
