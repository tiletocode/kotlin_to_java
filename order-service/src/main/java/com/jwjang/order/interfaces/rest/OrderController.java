package com.jwjang.order.interfaces.rest;

import com.jwjang.order.application.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "주문 생성, 조회, 취소 API")
public class OrderController {

    private final OrderApplicationService orderApplicationService;
    private final com.jwjang.order.infrastructure.client.OrderTransactionClient orderTransactionClient;

    public OrderController(OrderApplicationService orderApplicationService,
                           com.jwjang.order.infrastructure.client.OrderTransactionClient orderTransactionClient) {
        this.orderApplicationService = orderApplicationService;
        this.orderTransactionClient = orderTransactionClient;
    }

    /** 주문 생성 */
    @PostMapping
    public ResponseEntity<OrderView> createOrder(@RequestBody CreateOrderRequest request) {
        CreateOrderCommand command = new CreateOrderCommand(
            request.memberId(), request.shippingAddress(),
            request.orderLines().stream()
                .map(l -> new OrderLineRequest(l.skuId(), l.quantity()))
                .toList()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(orderApplicationService.createOrder(command));
    }

    /** Netty 트랜잭션 진입점 (APM에서 URL로 식별하기 위한 래퍼 엔드포인트) */
    @PostMapping("/netty")
    public ResponseEntity<NettyAcceptedResponse> createOrderViaNetty(@RequestBody CreateOrderRequest request,
                                                                      @RequestHeader(value = "X-Correlation-Id", required = false)
                                                                      String correlationIdHeader) {
        if (request.orderLines() == null || request.orderLines().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderLines must not be empty");
        }

        String correlationId = correlationIdHeader == null || correlationIdHeader.isBlank()
            ? UUID.randomUUID().toString()
            : correlationIdHeader.trim();

        CreateOrderCommand command = new CreateOrderCommand(
            request.memberId(), request.shippingAddress(),
            request.orderLines().stream()
                .map(l -> new OrderLineRequest(l.skuId(), l.quantity()))
                .toList()
        );
        orderTransactionClient.submitOrderAsync(command, correlationId);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .header("X-Correlation-Id", correlationId)
            .body(new NettyAcceptedResponse("ACCEPTED", correlationId, Instant.now().toString()));
    }

    /** 주문 상세 조회 */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderView> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderApplicationService.getOrder(orderId));
    }

    /** 회원별 주문 목록 조회 */
    @GetMapping("/members/{memberId}")
    public ResponseEntity<Page<OrderView>> getOrdersByMember(@PathVariable Long memberId,
                                                              @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(orderApplicationService.getOrdersByMember(memberId, pageable));
    }

    /** 내 주문 목록 (쿼리파라미터 방식) */
    @GetMapping
    public ResponseEntity<Page<OrderView>> getMyOrders(@RequestParam Long memberId,
                                                        @PageableDefault(size = 100) Pageable pageable) {
        return ResponseEntity.ok(orderApplicationService.getOrdersByMember(memberId, pageable));
    }

    /** 주문 취소 */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderView> cancelOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderApplicationService.cancelOrder(orderId));
    }

    // --- Request DTOs ---
    record CreateOrderRequest(Long memberId, String shippingAddress, List<OrderLineRequestDto> orderLines) {}
    record OrderLineRequestDto(Long skuId, int quantity) {}
    record NettyAcceptedResponse(String status, String correlationId, String acceptedAt) {}
}
