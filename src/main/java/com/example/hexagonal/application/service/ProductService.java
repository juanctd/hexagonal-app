package com.example.hexagonal.application.service;

import com.example.hexagonal.application.port.in.ProductQueryUseCase;
import com.example.hexagonal.application.port.in.ProductUseCase;
import com.example.hexagonal.application.port.out.NotificationPort;
import com.example.hexagonal.application.port.out.ProductRepositoryPort;
import com.example.hexagonal.domain.exception.ProductNotFoundException;
import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * ============================================================
 * SERVICIO DE APLICACIÓN
 * ============================================================
 * Implementa los PUERTOS DE ENTRADA (Port IN):
 *   - ProductUseCase
 *   - ProductQueryUseCase
 *
 * Usa los PUERTOS DE SALIDA (Port OUT) mediante inyección:
 *   - ProductRepositoryPort  → no sabe si es JPA, Mongo, etc.
 *   - NotificationPort       → no sabe si es email, Kafka, etc.
 *
 * Esta clase ORQUESTA el flujo sin saber cómo se persiste o
 * cómo se notifica. Solo conoce el DOMINIO y los PUERTOS.
 * ============================================================
 */
@Service
@Transactional
public class ProductService implements ProductUseCase, ProductQueryUseCase {

    private static final int LOW_STOCK_THRESHOLD = 5;

    // ============================================================
    // DEPENDENCIAS = PUERTOS DE SALIDA (interfaces, no implementaciones)
    // ============================================================
    private final ProductRepositoryPort productRepository;  // Port OUT
    private final NotificationPort notificationPort;        // Port OUT

    public ProductService(ProductRepositoryPort productRepository,
                          NotificationPort notificationPort) {
        this.productRepository = productRepository;
        this.notificationPort = notificationPort;
    }

    // ============================================================
    // IMPLEMENTACIÓN PORT IN: ProductUseCase
    // ============================================================

    @Override
    public Product createProduct(CreateProductCommand command) {
        // 1. Validar regla de negocio: nombre único
        if (productRepository.existsByName(command.name())) {
            throw new IllegalArgumentException(
                "Ya existe un producto con el nombre: " + command.name()
            );
        }

        // 2. Crear la entidad de dominio (lógica en el dominio)
        Product product = Product.create(
                command.name(),
                command.description(),
                command.price(),
                command.stock(),
                command.category()
        );

        // 3. Persistir usando Port OUT
        Product savedProduct = productRepository.save(product);

        // 4. Notificar usando Port OUT (el servicio no sabe cómo)
        notificationPort.notifyProductCreated(savedProduct);

        return savedProduct;
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Override
    public Product updateProductPrice(Long productId, BigDecimal newPrice) {
        // 1. Obtener el producto del Port OUT
        Product product = getProductById(productId);

        // 2. Delegar la lógica de negocio AL DOMINIO
        product.updatePrice(newPrice);

        // 3. Persistir usando Port OUT
        return productRepository.save(product);
    }

    @Override
    public Product sellProduct(Long productId, int quantity) {
        Product product = getProductById(productId);

        // Lógica de negocio en el dominio (puede lanzar excepciones de dominio)
        product.reduceStock(quantity);

        Product updated = productRepository.save(product);

        // Notificar si el stock es bajo
        if (updated.getStock() <= LOW_STOCK_THRESHOLD) {
            notificationPort.notifyLowStock(updated, LOW_STOCK_THRESHOLD);
        }

        return updated;
    }

    @Override
    public void deleteProduct(Long productId) {
        if (!productRepository.findById(productId).isPresent()) {
            throw new ProductNotFoundException(productId);
        }
        productRepository.deleteById(productId);
    }

    // ============================================================
    // IMPLEMENTACIÓN PORT IN: ProductQueryUseCase
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(ProductCategory category) {
        return productRepository.findByCategory(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailable();
    }
}
