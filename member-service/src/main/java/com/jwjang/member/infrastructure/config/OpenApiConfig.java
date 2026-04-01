package com.jwjang.member.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI memberOpenApi() {
        OpenAPI openAPI = new OpenAPI()
            .info(new Info()
                .title("Member Service API")
                .version("v1")
                .description("""
                    Membership bounded context API.

                    Known downstream calls:
                    - synchronous: none
                    - async publish: none
                    - async subscribe: none

                    Primary responsibility:
                    - member registration, login, profile management, withdrawal
                    - JWT issuance for authenticated clients
                    """.stripIndent()));
        openAPI.addExtension("x-service-dependencies", Map.of(
                "synchronousCalls", List.of(),
                "asyncPublishes", List.of(),
                "asyncSubscriptions", List.of()
            ));
        return openAPI;
    }
}