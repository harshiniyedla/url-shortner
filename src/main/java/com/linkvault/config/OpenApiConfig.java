package com.linkvault.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI linkVaultOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LinkVault REST API")
                        .description("REST API documentation for LinkVault URL Shortener and User Management.")
                        .version("1.0.0"));
    }
}
