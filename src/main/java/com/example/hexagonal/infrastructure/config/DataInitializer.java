package com.example.hexagonal.infrastructure.config;

import com.example.hexagonal.application.port.in.ProductUseCase;
import com.example.hexagonal.domain.model.ProductCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Datos de prueba al iniciar la aplicación.
 * Solo activo en desarrollo.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initData(ProductUseCase productUseCase) {
        return args -> {
            log.info("=== Cargando datos de ejemplo ===");

            productUseCase.createProduct(new ProductUseCase.CreateProductCommand(
                    "MacBook Pro M3", "Laptop Apple 14 pulgadas", new BigDecimal("8500000"), 10, ProductCategory.ELECTRONICS));

            productUseCase.createProduct(new ProductUseCase.CreateProductCommand(
                    "Clean Code", "Libro de Robert C. Martin", new BigDecimal("85000"), 25, ProductCategory.BOOKS));

            productUseCase.createProduct(new ProductUseCase.CreateProductCommand(
                    "Camiseta Nike Dri-FIT", "Camiseta deportiva talla M", new BigDecimal("120000"), 50, ProductCategory.CLOTHING));

            productUseCase.createProduct(new ProductUseCase.CreateProductCommand(
                    "Balón de Fútbol Adidas", "Balón oficial tamaño 5", new BigDecimal("180000"), 3, ProductCategory.SPORTS));

            productUseCase.createProduct(new ProductUseCase.CreateProductCommand(
                    "Café Juan Valdez Premium", "Café molido 500g", new BigDecimal("32000"), 0, ProductCategory.FOOD));

            log.info("=== Datos de ejemplo cargados exitosamente ===");
            log.info(">>> Swagger UI: http://localhost:8080/swagger-ui.html");
            log.info(">>> H2 Console: http://localhost:8080/h2-console");
        };
    }
}
