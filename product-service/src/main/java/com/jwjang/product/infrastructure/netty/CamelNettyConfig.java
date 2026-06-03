package com.jwjang.product.infrastructure.netty;

import org.apache.camel.CamelContext;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CamelNettyConfig {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public CamelContext camelContext(List<RouteBuilder> routeBuilders) throws Exception {
        CamelContext camelContext = new DefaultCamelContext();
        for (RouteBuilder routeBuilder : routeBuilders) {
            camelContext.addRoutes(routeBuilder);
        }
        return camelContext;
    }
}
