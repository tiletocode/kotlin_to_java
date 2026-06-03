package com.jwjang.product.infrastructure.netty;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jwjang.product.application.service.DeductStockCommand;
import com.jwjang.product.application.service.ProductApplicationService;
import com.jwjang.product.application.service.RestoreStockCommand;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Camel Netty4 TCP 라우트.
 * order-service의 테스트용 재고 명령을 수신해 기존 도메인 서비스를 호출한다.
 */
@Component
public class StockCommandNettyRoute extends RouteBuilder {

    private final ProductApplicationService productApplicationService;
    private final ObjectMapper objectMapper;
    private final int port;

    public StockCommandNettyRoute(ProductApplicationService productApplicationService,
                                  ObjectMapper objectMapper,
                                  @Value("${service.stock.netty.port}") int port) {
        this.productApplicationService = productApplicationService;
        this.objectMapper = objectMapper;
        this.port = port;
    }

    @Override
    public void configure() {
        onException(Exception.class)
            .handled(true)
            .process(exchange -> {
                Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                String response = objectMapper.writeValueAsString(Map.of(
                    "success", false,
                    "message", exception != null ? exception.getMessage() : "Unhandled stock command error"
                ));
                exchange.getMessage().setBody(response + "\n");
            });

        fromF("netty4:tcp://0.0.0.0:%d?sync=true&textline=true&decoderMaxLineLength=65536", port)
            .routeId("stock-command-netty-route")
            .process(exchange -> {
                String body = exchange.getIn().getBody(String.class);
                if (body == null || body.isBlank()) {
                    throw new IllegalArgumentException("Stock command payload is empty");
                }

                StockCommandRequest command = objectMapper.readValue(body.trim(), StockCommandRequest.class);
                if ("DEDUCT".equalsIgnoreCase(command.action())) {
                    productApplicationService.deductStock(new DeductStockCommand(command.skuId(), command.quantity()));
                } else if ("RESTORE".equalsIgnoreCase(command.action())) {
                    productApplicationService.restoreStock(new RestoreStockCommand(command.skuId(), command.quantity()));
                } else {
                    throw new IllegalArgumentException("Unsupported action: " + command.action());
                }

                String response = objectMapper.writeValueAsString(Map.of(
                    "success", true,
                    "message", "OK"
                ));
                exchange.getMessage().setBody(response + "\n");
            });
    }

    private record StockCommandRequest(String action, Long skuId, int quantity) {}
}
