package com.example.hexagonal.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Swagger / OpenAPI 3.
 * Accede en: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hexagonal Architecture API")
                        .version("1.0.0")
                        .description("""
                                API de ejemplo con Arquitectura Hexagonal (Ports & Adapters).
                                
                                **Capas:**
                                - **Dominio**: Product, ProductCategory (sin dependencias)
                                - **Aplicación**: ProductService implementa Port IN, usa Port OUT
                                - **Infraestructura**: Adaptadores REST (entrada) y JPA (salida)
                                """)
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@example.com")));
    }
}
