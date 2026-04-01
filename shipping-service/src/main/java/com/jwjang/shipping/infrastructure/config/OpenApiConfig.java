package com.jwjang.shipping.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shippingOpenApi() {
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("Shipping Service API")
                .version("v1")
                .description("""
                    Shipping bounded context API.

                    Known downstream calls:
                    - synchronous: none
                    - async publish: SHIPMENT_STARTED
                    - async subscribe: ORDER_PAYMENT_COMPLETED, ORDER_CANCELLED

                    Main responsibility:
                    - shipment lookup APIs
                    - event-driven shipment creation and cancellation
                    """.stripIndent()));
        openAPI.addExtension("x-service-dependencies", Map.of(
                "synchronousCalls", List.of(),
                "asyncPublishes", List.of("SHIPMENT_STARTED"),
                "asyncSubscriptions", List.of("ORDER_PAYMENT_COMPLETED", "ORDER_CANCELLED")
            ));
        return openAPI;
    }
}