dependencies {
    implementation("org.springframework.cloud:spring-cloud-starter-gateway")
    // API Docs 통합 (각 서비스의 /v3/api-docs 를 하나의 Swagger UI로 집계)
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:2.8.6")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-client-discovery:3.1.3")
}
