package com.jwjang.order.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderOpenApi() {
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("Order Service API")
                .version("v1")
                .description("""
                    Ordering bounded context API.

                    Known downstream calls:
                    - synchronous: product-service (/api/v1/products/skus/{skuId}, /deduct, /restore)
                    - async publish: ORDER_CREATED, ORDER_PAYMENT_REQUESTED, ORDER_CANCELLED
                    - async subscribe: ORDER_PAYMENT_COMPLETED

                    Main responsibility:
                    - order creation, lookup, cancellation
                    - saga orchestration around payment result handling
                    """.stripIndent()));
        openAPI.addExtension("x-service-dependencies", Map.of(
                "synchronousCalls", List.of("product-service"),
                "asyncPublishes", List.of("ORDER_CREATED", "ORDER_PAYMENT_REQUESTED", "ORDER_CANCELLED"),
                "asyncSubscriptions", List.of("ORDER_PAYMENT_COMPLETED")
            ));
        return openAPI;
    }
}