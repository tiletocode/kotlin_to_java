package com.jwjang.payment.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI paymentOpenApi() {
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("Payment Service API")
                .version("v1")
                .description("""
                    Payment bounded context API.

                    Known downstream calls:
                    - synchronous: none in current implementation
                    - async publish: ORDER_PAYMENT_COMPLETED
                    - async subscribe: ORDER_PAYMENT_REQUESTED, ORDER_CANCELLED

                    Notes:
                    - domain processing is currently event-driven
                    - external PG integration is simulated inside the service
                    """.stripIndent()));
        openAPI.addExtension("x-service-dependencies", Map.of(
                "synchronousCalls", List.of(),
                "asyncPublishes", List.of("ORDER_PAYMENT_COMPLETED"),
                "asyncSubscriptions", List.of("ORDER_PAYMENT_REQUESTED", "ORDER_CANCELLED")
            ));
        return openAPI;
    }
}