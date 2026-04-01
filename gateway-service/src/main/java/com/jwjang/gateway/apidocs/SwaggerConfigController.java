package com.jwjang.gateway.apidocs;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SwaggerConfigController {

    private final ApiDocsServiceRegistry serviceRegistry;

    public SwaggerConfigController(ApiDocsServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }

    @GetMapping("/swagger-config")
    public Map<String, Object> swaggerConfig() {
        List<Map<String, String>> urls = serviceRegistry.listServices().stream()
            .map(service -> Map.of(
                "name", service.displayName(),
                "url", "/apidocs/" + service.serviceName() + "/v3/api-docs"
            ))
            .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("urls", urls);
        if (!urls.isEmpty()) {
            response.put("urls.primaryName", urls.get(0).get("name"));
        }
        return response;
    }
}