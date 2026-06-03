dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")

    // DB
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")

    // Cache
    implementation("org.springframework.boot:spring-boot-starter-cache")

    // Camel Netty4 (테스트용 재고 명령 수신)
    implementation("org.apache.camel:camel-core:2.25.4") {
        exclude(group = "org.glassfish.jaxb", module = "jaxb-runtime")
        exclude(group = "org.glassfish.jaxb", module = "jaxb-core")
        exclude(group = "com.sun.xml.bind", module = "jaxb-impl")
        exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    }
    implementation("org.apache.camel:camel-netty4:2.25.4") {
        exclude(group = "org.glassfish.jaxb", module = "jaxb-runtime")
        exclude(group = "org.glassfish.jaxb", module = "jaxb-core")
        exclude(group = "com.sun.xml.bind", module = "jaxb-impl")
        exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    }
    implementation("javax.xml.bind:jaxb-api:2.3.1")

    // API Docs
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")

    testImplementation("com.h2database:h2")
}
