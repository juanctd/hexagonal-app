package com.example.hexagonal.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ============================================================
 * CAPA DE DOMINIO - Modelo de Negocio Puro
 * ============================================================
 * Esta clase NO tiene dependencias de frameworks (ni Spring,
 * ni JPA, ni Lombok). Es el núcleo de la arquitectura hexagonal.
 * Contiene la lógica de negocio más importante.
 * ============================================================
 */
public class Product {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private ProductCategory category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor privado - usar factory methods
    private Product() {}

    /**
     * Factory method para crear un nuevo producto (sin ID aún)
     */
    public static Product create(String name, String description, BigDecimal price,
                                  Integer stock, ProductCategory category) {
        validateName(name);
        validatePrice(price);
        validateStock(stock);

        Product product = new Product();
        product.name = name;
        product.description = description;
        product.price = price;
        product.stock = stock;
        product.category = category;
        product.createdAt = LocalDateTime.now();
        product.updatedAt = LocalDateTime.now();
        return product;
    }

    /**
     * Factory method para reconstruir desde persistencia
     */
    public static Product reconstitute(Long id, String name, String description,
                                        BigDecimal price, Integer stock,
                                        ProductCategory category,
                                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        Product product = new Product();
        product.id = id;
        product.name = name;
        product.description = description;
        product.price = price;
        product.stock = stock;
        product.category = category;
        product.createdAt = createdAt;
        product.updatedAt = updatedAt;
        return product;
    }

    // ============================================================
    // LÓGICA DE NEGOCIO - Aquí vive el comportamiento del dominio
    // ============================================================

    public void updatePrice(BigDecimal newPrice) {
        validatePrice(newPrice);
        this.price = newPrice;
        this.updatedAt = LocalDateTime.now();
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser positiva");
        }
        this.stock += quantity;
        this.updatedAt = LocalDateTime.now();
    }

    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad a reducir debe ser positiva");
        }
        if (this.stock < quantity) {
            throw new IllegalStateException(
                String.format("Stock insuficiente. Disponible: %d, Solicitado: %d", this.stock, quantity)
            );
        }
        this.stock -= quantity;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isAvailable() {
        return this.stock > 0;
    }

    public boolean isExpensive() {
        return this.price.compareTo(new BigDecimal("1000000")) > 0;
    }

    // ============================================================
    // VALIDACIONES DE DOMINIO
    // ============================================================

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar 100 caracteres");
        }
    }

    private static void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }
    }

    private static void validateStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    // ============================================================
    // GETTERS - Sin setters públicos para proteger el estado
    // ============================================================

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Integer getStock() { return stock; }
    public ProductCategory getCategory() { return category; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + ", stock=" + stock + "}";
    }
}
