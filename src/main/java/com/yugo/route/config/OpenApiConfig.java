package com.yugo.route.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI yugoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Yugo Route Service API")
                        .description("API for managing bus routes, stops, and fares")
                        .version("v1.0"));
    }

    @Bean
    public GroupedOpenApi routeApi() {
        return GroupedOpenApi.builder()
                .group("routes")
                .pathsToMatch("/api/routes/**")
                .build();
    }

    @Bean
    public GroupedOpenApi stopApi() {
        return GroupedOpenApi.builder()
                .group("stops")
                .pathsToMatch("/api/stops/**")
                .build();
    }

    @Bean
    public GroupedOpenApi fareApi() {
        return GroupedOpenApi.builder()
                .group("fares")
                .pathsToMatch("/api/fares/**")
                .build();
    }
    @Bean
    public GroupedOpenApi healthApi() {
        return GroupedOpenApi.builder()
                .group("health")
                .pathsToMatch("/actuator/health/**")
                .build();
    }
    @Bean
    public GroupedOpenApi openApi() {
        return GroupedOpenApi.builder()
                .group("openapi")
                .pathsToMatch("/docs/*")
                .build();
    }
}