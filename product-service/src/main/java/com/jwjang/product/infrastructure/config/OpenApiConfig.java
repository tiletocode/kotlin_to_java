package com.jwjang.product.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productOpenApi() {
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("Product Service API")
                .version("v1")
                .description("""
                    Product bounded context API.

                    Known downstream calls:
                    - synchronous: none
                    - async publish: none
                    - async subscribe: none

                    Main consumers:
                    - gateway-service for client-facing catalog APIs
                    - order-service for SKU lookup and stock compensation APIs
                    """.stripIndent()));
        openAPI.addExtension("x-service-dependencies", Map.of(
                "synchronousCalls", List.of(),
                "asyncPublishes", List.of(),
                "asyncSubscriptions", List.of()
            ));
        return openAPI;
    }
}