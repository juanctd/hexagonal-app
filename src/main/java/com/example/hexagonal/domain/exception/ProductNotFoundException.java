package com.example.hexagonal.domain.exception;

/**
 * ============================================================
 * EXCEPCIONES DE DOMINIO
 * ============================================================
 * Excepciones específicas del dominio que representan
 * situaciones de negocio inválidas. Sin dependencias externas.
 * ============================================================
 */
public class ProductNotFoundException extends RuntimeException {

    private final Long productId;

    public ProductNotFoundException(Long productId) {
        super("Producto no encontrado con ID: " + productId);
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }
}
