package com.jwjang.order.infrastructure.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Camel Netty4 기반 재고 명령 전송 클라이언트.
 * 테스트 트랜잭션에서 Feign 재고 호출을 대체한다.
 */
@Component
public class CamelNettyStockCommandClient implements StockCommandClient, InitializingBean, DisposableBean {

    private final ObjectMapper objectMapper;
    private final String host;
    private final int port;
    private final long timeoutMs;

    private CamelContext camelContext;
    private ProducerTemplate producerTemplate;
    private String endpointUri;

    public CamelNettyStockCommandClient(ObjectMapper objectMapper,
                                        @Value("${service.product.netty.host}") String host,
                                        @Value("${service.product.netty.port}") int port,
                                        @Value("${service.product.netty.timeout-ms}") long timeoutMs) {
        this.objectMapper = objectMapper;
        this.host = host;
        this.port = port;
        this.timeoutMs = timeoutMs;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.camelContext = new DefaultCamelContext();
        this.camelContext.start();
        this.producerTemplate = camelContext.createProducerTemplate();
        this.endpointUri = "netty4:tcp://" + host + ":" + port
            + "?sync=true&textline=true&requestTimeout=" + timeoutMs;
    }

    @Override
    public void destroy() throws Exception {
        if (producerTemplate != null) {
            producerTemplate.stop();
        }
        if (camelContext != null) {
            camelContext.stop();
        }
    }

    @Override
    public void deductStock(Long skuId, int quantity) {
        send("DEDUCT", skuId, quantity);
    }

    @Override
    public void restoreStock(Long skuId, int quantity) {
        send("RESTORE", skuId, quantity);
    }

    private void send(String action, Long skuId, int quantity) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                "action", action,
                "skuId", skuId,
                "quantity", quantity
            )) + "\n";

            String response = producerTemplate.requestBody(endpointUri, payload, String.class);
            if (response == null) {
                throw new IllegalStateException("Empty response from product stock command endpoint");
            }

            StockCommandResponse result = objectMapper.readValue(response.trim(), StockCommandResponse.class);
            if (!result.success()) {
                throw new IllegalStateException("Stock command failed: " + result.message());
            }
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize or parse stock command payload", e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send stock command via Camel Netty4", e);
        }
    }

    private record StockCommandResponse(boolean success, String message) {}
}
