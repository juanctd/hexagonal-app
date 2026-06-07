package com.example.hexagonal.infrastructure.adapter.out.persistence;

import com.example.hexagonal.application.port.out.ProductRepositoryPort;
import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;
import com.example.hexagonal.infrastructure.adapter.out.persistence.entity.ProductJpaEntity;
import com.example.hexagonal.infrastructure.adapter.out.persistence.mapper.ProductPersistenceMapper;
import com.example.hexagonal.infrastructure.adapter.out.persistence.repository.SpringProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * ADAPTADOR DE SALIDA - Persistencia JPA
 * ============================================================
 * Implementa el PORT OUT: ProductRepositoryPort.
 * La aplicación no sabe que aquí se usa JPA / H2.
 * Si mañana se cambia a MongoDB, solo se cambia este adaptador.
 *
 * Patrón: "Implements the Port, delegates to JPA"
 * ============================================================
 */
@Component
public class ProductJpaAdapter implements ProductRepositoryPort {

    private final SpringProductRepository jpaRepository;
    private final ProductPersistenceMapper mapper;

    public ProductJpaAdapter(SpringProductRepository jpaRepository,
                              ProductPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = mapper.toEntity(product);
        ProductJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Product> findByCategory(ProductCategory category) {
        return jpaRepository.findByCategory(category)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Product> findAvailable() {
        return jpaRepository.findAvailable()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
