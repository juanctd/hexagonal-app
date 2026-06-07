package com.example.hexagonal.application.port.out;

import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;

import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * PORT OUT (Puerto de Salida / Driven Port)
 * ============================================================
 * Define lo que la aplicación NECESITA del exterior para funcionar.
 * La aplicación depende de esta INTERFAZ, no de implementaciones.
 *
 * Los adaptadores de salida (JPA, MongoDB, llamadas HTTP a otros
 * servicios) implementan este puerto.
 *
 * Esto permite cambiar la base de datos sin tocar la lógica de negocio.
 * ============================================================
 */
public interface ProductRepositoryPort {

    /**
     * Persiste un producto (crear o actualizar).
     * @param product Producto a guardar
     * @return Producto con ID asignado
     */
    Product save(Product product);

    /**
     * Busca un producto por ID.
     * @param id Identificador del producto
     * @return Optional con el producto si existe
     */
    Optional<Product> findById(Long id);

    /**
     * Retorna todos los productos.
     */
    List<Product> findAll();

    /**
     * Busca productos por categoría.
     */
    List<Product> findByCategory(ProductCategory category);

    /**
     * Busca productos con stock mayor a cero.
     */
    List<Product> findAvailable();

    /**
     * Verifica si existe un producto con el nombre dado.
     */
    boolean existsByName(String name);

    /**
     * Elimina un producto por ID.
     */
    void deleteById(Long id);
}
