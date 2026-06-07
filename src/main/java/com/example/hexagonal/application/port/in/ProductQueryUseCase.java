package com.example.hexagonal.application.port.in;

import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;

import java.util.List;

/**
 * ============================================================
 * PORT IN - Consultas (separado del comando por CQRS ligero)
 * ============================================================
 * Separa las operaciones de consulta de las de comando.
 * Permite evolucionar lectura y escritura de forma independiente.
 * ============================================================
 */
public interface ProductQueryUseCase {

    /**
     * Obtiene todos los productos disponibles.
     */
    List<Product> getAllProducts();

    /**
     * Busca productos por categoría.
     */
    List<Product> getProductsByCategory(ProductCategory category);

    /**
     * Busca productos disponibles (con stock > 0).
     */
    List<Product> getAvailableProducts();
}
