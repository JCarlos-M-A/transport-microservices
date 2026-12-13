package com.mobility.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("Servicio de autenticación de transporte")
                .version("1.0.0")
                .description("Autenticación del usuario administrador y emisión de tokens JWT para acceder al servicio de transporte."));
    }
}

