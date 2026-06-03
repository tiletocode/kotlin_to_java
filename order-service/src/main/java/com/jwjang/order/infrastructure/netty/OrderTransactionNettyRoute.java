package com.jwjang.order.infrastructure.netty;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jwjang.order.application.service.CreateOrderCommand;
import com.jwjang.order.application.service.OrderApplicationService;
import com.jwjang.order.application.service.OrderLineRequest;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import io.home.test.util.W;

@Component
public class OrderTransactionNettyRoute extends RouteBuilder {

    private static final Logger log = LoggerFactory.getLogger(OrderTransactionNettyRoute.class);
    private static final String CORRELATION_ID_KEY = "correlationId";

    private final OrderApplicationService orderApplicationService;
    private final ObjectMapper objectMapper;
    private final int port;

    public OrderTransactionNettyRoute(OrderApplicationService orderApplicationService,
                                      ObjectMapper objectMapper,
                                      @Value("${service.order.netty.port}") int port) {
        this.orderApplicationService = orderApplicationService;
        this.objectMapper = objectMapper;
        this.port = port;
    }

    @Override
    public void configure() {
        onException(Exception.class)
            .handled(true)
            .process(exchange -> {
                Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                String correlationId = exchange.getProperty(CORRELATION_ID_KEY, String.class);
                log.error("Failed netty order transaction. correlationId={}",
                    correlationId != null ? correlationId : "unknown", exception);
            });

        fromF("netty4:tcp://0.0.0.0:%d?sync=false&textline=true&decoderMaxLineLength=65536", port)
            .routeId("order-transaction-netty-route")
            .process(exchange -> {
                String body = exchange.getIn().getBody(String.class);
                if (body == null || body.isBlank()) {
                    throw new IllegalArgumentException("Order transaction payload is empty");
                }

                OrderTransactionRequest request = objectMapper.readValue(body.trim(), OrderTransactionRequest.class);
                String correlationId = normalizeCorrelationId(request.correlationId());
                exchange.setProperty(CORRELATION_ID_KEY, correlationId);

                MDC.put(CORRELATION_ID_KEY, correlationId);
                CreateOrderCommand command = new CreateOrderCommand(
                    request.memberId(),
                    request.shippingAddress(),
                    request.orderLines().stream()
                        .map(line -> new OrderLineRequest(line.skuId(), line.quantity()))
                        .toList()
                );

                CompletableFuture.runAsync(W.trace(() -> {
                    try {
                        log.info("Processing netty order transaction. correlationId={}", correlationId);
                        var orderView = orderApplicationService.createOrder(command);
                        log.info("Completed netty order transaction. correlationId={}, orderId={}", correlationId, orderView.id());
                    } finally {
                        MDC.remove(CORRELATION_ID_KEY);
                    }
                }));
            });
    }

    private String normalizeCorrelationId(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return correlationId.trim();
    }

    private record OrderTransactionRequest(String correlationId, Long memberId, String shippingAddress,
                                           List<OrderLineRequestDto> orderLines) {}

    private record OrderLineRequestDto(Long skuId, int quantity) {}
}