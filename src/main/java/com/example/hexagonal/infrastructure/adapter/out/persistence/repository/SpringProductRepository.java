package com.example.hexagonal.infrastructure.adapter.out.persistence.repository;

import com.example.hexagonal.domain.model.ProductCategory;
import com.example.hexagonal.infrastructure.adapter.out.persistence.entity.ProductJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA - Detalle de implementación de infraestructura.
 * Solo conocido por el adaptador de persistencia.
 */
@Repository
public interface SpringProductRepository extends JpaRepository<ProductJpaEntity, Long> {

    List<ProductJpaEntity> findByCategory(ProductCategory category);

    @Query("SELECT p FROM ProductJpaEntity p WHERE p.stock > 0")
    List<ProductJpaEntity> findAvailable();

    boolean existsByName(String name);
}
