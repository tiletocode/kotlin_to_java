package com.jwjang.order.infrastructure.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jwjang.order.application.service.CreateOrderCommand;
import com.jwjang.order.application.service.OrderLineRequest;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.impl.DefaultCamelContext;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CamelNettyOrderTransactionClient implements OrderTransactionClient, InitializingBean, DisposableBean {

    private final ObjectMapper objectMapper;
    private final String host;
    private final int port;
    private final long timeoutMs;

    private CamelContext camelContext;
    private ProducerTemplate producerTemplate;
    private String endpointUri;

    public CamelNettyOrderTransactionClient(ObjectMapper objectMapper,
                                            @Value("${service.order.netty.host:localhost}") String host,
                                            @Value("${service.order.netty.port:5150}") int port,
                                            @Value("${service.order.netty.timeout-ms:3000}") long timeoutMs) {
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
            + "?sync=false&textline=true&requestTimeout=" + timeoutMs;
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
    public void submitOrderAsync(CreateOrderCommand command, String correlationId) {
        try {
            String payload = objectMapper.writeValueAsString(new OrderTransactionRequest(
                correlationId,
                command.memberId(),
                command.shippingAddress(),
                command.orderLineRequests().stream()
                    .map(line -> new OrderLineRequestDto(line.skuId(), line.quantity()))
                    .toList()
            )) + "\n";

            producerTemplate.sendBody(endpointUri, payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize order transaction payload", e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send order transaction via Camel Netty4", e);
        }
    }

    private record OrderTransactionRequest(String correlationId, Long memberId, String shippingAddress,
                                           List<OrderLineRequestDto> orderLines) {}

    private record OrderLineRequestDto(Long skuId, int quantity) {}
}
