package com.jwjang.gateway.apidocs;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ApiDocsDiscoveryProperties.class)
public class ApiDocsDiscoveryConfig {
}