package com.example.hexagonal.infrastructure.adapter.in.web.dto;

import com.example.hexagonal.domain.model.ProductCategory;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================
 * DTOs - Capa de Transporte REST
 * ============================================================
 * Los DTOs son específicos de la capa de infraestructura.
 * El dominio nunca conoce estos objetos.
 * ============================================================
 */
public class ProductDto {

    // ---- REQUEST ----

    public record CreateProductRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
            String name,

            @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
            String description,

            @NotNull(message = "El precio es obligatorio")
            @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
            BigDecimal price,

            @NotNull(message = "El stock es obligatorio")
            @Min(value = 0, message = "El stock no puede ser negativo")
            Integer stock,

            @NotNull(message = "La categoría es obligatoria")
            ProductCategory category
    ) {}

    public record UpdatePriceRequest(
            @NotNull(message = "El precio es obligatorio")
            @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
            BigDecimal price
    ) {}

    public record SellProductRequest(
            @Min(value = 1, message = "La cantidad debe ser al menos 1")
            int quantity
    ) {}

    // ---- RESPONSE ----

    @Builder
    public record ProductResponse(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer stock,
            String category,
            boolean available,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}
