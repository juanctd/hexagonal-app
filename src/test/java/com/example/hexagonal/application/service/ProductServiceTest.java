package com.example.hexagonal.application.service;

import com.example.hexagonal.application.port.in.ProductUseCase;
import com.example.hexagonal.application.port.out.NotificationPort;
import com.example.hexagonal.application.port.out.ProductRepositoryPort;
import com.example.hexagonal.domain.exception.ProductNotFoundException;
import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ============================================================
 * TEST UNITARIO - ProductService
 * ============================================================
 * Prueba la lógica de aplicación usando MOCKS de los puertos.
 * No necesita Spring ni base de datos: puro Java.
 * ============================================================
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - Tests Unitarios")
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepository;  // Mock del Port OUT

    @Mock
    private NotificationPort notificationPort;        // Mock del Port OUT

    @InjectMocks
    private ProductService productService;

    private ProductUseCase.CreateProductCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = new ProductUseCase.CreateProductCommand(
                "Producto Test",
                "Descripción de prueba",
                new BigDecimal("50000"),
                10,
                ProductCategory.ELECTRONICS
        );
    }

    @Test
    @DisplayName("Debe crear producto exitosamente cuando el nombre no existe")
    void shouldCreateProductSuccessfully() {
        // Arrange
        when(productRepository.existsByName("Producto Test")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            return Product.reconstitute(1L, p.getName(), p.getDescription(),
                    p.getPrice(), p.getStock(), p.getCategory(),
                    p.getCreatedAt(), p.getUpdatedAt());
        });

        // Act
        Product result = productService.createProduct(validCommand);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Producto Test");
        assertThat(result.getPrice()).isEqualByComparingTo("50000");

        verify(productRepository).existsByName("Producto Test");
        verify(productRepository).save(any(Product.class));
        verify(notificationPort).notifyProductCreated(any(Product.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el nombre ya existe")
    void shouldThrowWhenNameAlreadyExists() {
        // Arrange
        when(productRepository.existsByName("Producto Test")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> productService.createProduct(validCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe un producto con el nombre");

        verify(productRepository, never()).save(any());
        verify(notificationPort, never()).notifyProductCreated(any());
    }

    @Test
    @DisplayName("Debe lanzar ProductNotFoundException cuando el ID no existe")
    void shouldThrowWhenProductNotFound() {
        // Arrange
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Debe notificar stock bajo al vender cuando queda poco stock")
    void shouldNotifyLowStockAfterSelling() {
        // Arrange
        Product product = Product.reconstitute(1L, "Test", "Desc",
                new BigDecimal("1000"), 6, ProductCategory.ELECTRONICS, null, null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        productService.sellProduct(1L, 2); // stock queda en 4 (< threshold 5)

        // Assert
        verify(notificationPort).notifyLowStock(any(Product.class), eq(5));
    }

    @Test
    @DisplayName("Debe lanzar excepción al vender más del stock disponible")
    void shouldThrowWhenInsufficientStock() {
        // Arrange
        Product product = Product.reconstitute(1L, "Test", "Desc",
                new BigDecimal("1000"), 2, ProductCategory.ELECTRONICS, null, null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // Act & Assert
        assertThatThrownBy(() -> productService.sellProduct(1L, 5))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Stock insuficiente");
    }
}
