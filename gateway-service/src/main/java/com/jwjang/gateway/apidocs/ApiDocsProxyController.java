package com.jwjang.gateway.apidocs;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
public class ApiDocsProxyController {

    private final WebClient webClient;
    private final ApiDocsServiceRegistry serviceRegistry;

    public ApiDocsProxyController(WebClient.Builder webClientBuilder,
                                  ApiDocsServiceRegistry serviceRegistry) {
        this.webClient = webClientBuilder.build();
        this.serviceRegistry = serviceRegistry;
    }

    @GetMapping(value = "/apidocs/{serviceName}/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<String>> proxyApiDocs(@PathVariable String serviceName) {
        URI serviceUri = serviceRegistry.resolveServiceUri(serviceName)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "API docs target service not found: " + serviceName));

        URI targetUri = UriComponentsBuilder.fromUri(serviceUri)
            .path("/v3/api-docs")
            .build(true)
            .toUri();

        return webClient.get()
            .uri(targetUri)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .toEntity(String.class)
            .map(entity -> ResponseEntity.status(entity.getStatusCode())
                .contentType(resolveContentType(entity.getHeaders()))
                .body(entity.getBody()))
            .onErrorResume(WebClientResponseException.class, exception -> Mono.just(
                ResponseEntity.status(exception.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(exception.getResponseBodyAsString())
            ));
    }

    private MediaType resolveContentType(HttpHeaders headers) {
        MediaType contentType = headers.getContentType();
        return contentType != null ? contentType : MediaType.APPLICATION_JSON;
    }
}