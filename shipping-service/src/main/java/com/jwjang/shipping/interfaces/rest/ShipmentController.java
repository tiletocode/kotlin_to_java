package com.jwjang.shipping.interfaces.rest;

import com.jwjang.shipping.application.service.ShipmentView;
import com.jwjang.shipping.application.service.ShippingApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/shipments")
@Tag(name = "Shipments", description = "배송 조회 API와 배송 상태 확인 API")
public class ShipmentController {

    private final ShippingApplicationService shippingApplicationService;

    public ShipmentController(ShippingApplicationService shippingApplicationService) {
        this.shippingApplicationService = shippingApplicationService;
    }

    /** 송장 번호로 배송 조회 */
    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<Object> getByTracking(@PathVariable String trackingNumber) {
        try {
            return ResponseEntity.ok(shippingApplicationService.getShipmentByTracking(trackingNumber));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    /** 주문번호로 배송 조회 */
    @GetMapping("/orders/{orderNumber}")
    public ResponseEntity<Object> getByOrderNumber(@PathVariable String orderNumber) {
        try {
            return ResponseEntity.ok(shippingApplicationService.getShipmentByOrderNumber(orderNumber));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("message", e.getMessage()));
        }
    }

    /** 회원별 배송 목록 조회 */
    @GetMapping("/members/{memberId}")
    public ResponseEntity<Page<ShipmentView>> getByMember(@PathVariable Long memberId,
                                                           @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(shippingApplicationService.getShipmentsByMember(memberId, pageable));
    }
}
