package com.example.hexagonal.application.port.in;

import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;

import java.math.BigDecimal;

/**
 * ============================================================
 * PORT IN (Puerto de Entrada / Driving Port)
 * ============================================================
 * Define los CASOS DE USO que el núcleo de la aplicación expone
 * hacia el exterior. Los adaptadores de entrada (REST, gRPC, CLI)
 * llaman a estos puertos para ejecutar lógica de negocio.
 *
 * El exterior NO conoce la implementación, solo esta interfaz.
 * ============================================================
 */
public interface ProductUseCase {

    /**
     * Crea un nuevo producto en el sistema.
     * @param command Datos necesarios para crear el producto
     * @return El producto recién creado con su ID asignado
     */
    Product createProduct(CreateProductCommand command);

    /**
     * Obtiene un producto por su identificador.
     * @param productId ID del producto
     * @return El producto encontrado
     * @throws com.example.hexagonal.domain.exception.ProductNotFoundException si no existe
     */
    Product getProductById(Long productId);

    /**
     * Actualiza el precio de un producto.
     * @param productId ID del producto
     * @param newPrice  Nuevo precio
     * @return El producto actualizado
     */
    Product updateProductPrice(Long productId, BigDecimal newPrice);

    /**
     * Reduce el stock de un producto (simula una venta).
     * @param productId ID del producto
     * @param quantity  Cantidad a reducir
     * @return El producto con stock actualizado
     */
    Product sellProduct(Long productId, int quantity);

    /**
     * Elimina un producto del sistema.
     * @param productId ID del producto a eliminar
     */
    void deleteProduct(Long productId);

    // ============================================================
    // COMMAND OBJECTS - Encapsulan los datos de entrada
    // Evitan cambios en la firma del método cuando se agregan campos
    // ============================================================

    record CreateProductCommand(
            String name,
            String description,
            BigDecimal price,
            Integer stock,
            ProductCategory category
    ) {}
}
