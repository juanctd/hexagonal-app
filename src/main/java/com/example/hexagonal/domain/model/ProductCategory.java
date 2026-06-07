package com.example.hexagonal.domain.model;

/**
 * Enumeración de categorías - pertenece al dominio
 */
public enum ProductCategory {
    ELECTRONICS("Electrónica"),
    CLOTHING("Ropa"),
    FOOD("Alimentos"),
    BOOKS("Libros"),
    SPORTS("Deportes"),
    OTHER("Otros");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
