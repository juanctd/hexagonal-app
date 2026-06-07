package com.example.hexagonal.infrastructure.adapter.out.persistence.mapper;

import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.infrastructure.adapter.out.persistence.entity.ProductJpaEntity;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 * MAPPER manual - Dominio <-> Entidad JPA
 * ============================================================
 * Convierte entre Product (dominio) y ProductJpaEntity (JPA).
 * Manual para evitar limitaciones de MapStruct con factory methods.
 * ============================================================
 */
@Component
public class ProductPersistenceMapper {

    public Product toDomain(ProductJpaEntity entity) {
        return Product.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStock(),
                entity.getCategory(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public ProductJpaEntity toEntity(Product product) {
        return ProductJpaEntity.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
