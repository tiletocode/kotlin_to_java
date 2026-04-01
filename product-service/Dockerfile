FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY gradlew .
COPY gradle gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY product-service/build.gradle.kts product-service/
COPY product-service/src product-service/src
RUN ./gradlew :product-service:bootJar -x test --no-daemon

FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
ENV WHATAP_HOME=/whatap
ARG JAR_FILE=/workspace/product-service/build/libs/*.jar
COPY whatap_apm/ /whatap/
COPY --from=build ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-javaagent:/whatap/whatap.agent-2.2.71.jar", "-Dwhatap.oname=product", "-jar", "/app.jar"]
