package com.example.hexagonal.infrastructure.adapter.in.web.controller;

import com.example.hexagonal.application.port.in.ProductQueryUseCase;
import com.example.hexagonal.application.port.in.ProductUseCase;
import com.example.hexagonal.domain.model.Product;
import com.example.hexagonal.domain.model.ProductCategory;
import com.example.hexagonal.infrastructure.adapter.in.web.dto.ProductDto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ============================================================
 * ADAPTADOR DE ENTRADA - REST Controller
 * ============================================================
 * Implementa la capa de entrada HTTP. Transforma:
 *   - HTTP Request → Command/Query → Port IN
 *   - Resultado del dominio → HTTP Response (DTO)
 *
 * El controlador NO tiene lógica de negocio.
 * Solo traduce entre HTTP y los Ports IN.
 * ============================================================
 */
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Productos", description = "API de gestión de productos")
public class ProductController {

    // ============================================================
    // DEPENDE DE LOS PUERTOS DE ENTRADA, no del servicio directamente
    // ============================================================
    private final ProductUseCase productUseCase;           // Port IN
    private final ProductQueryUseCase productQueryUseCase; // Port IN

    public ProductController(ProductUseCase productUseCase,
                              ProductQueryUseCase productQueryUseCase) {
        this.productUseCase = productUseCase;
        this.productQueryUseCase = productQueryUseCase;
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo producto")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        // 1. Transformar DTO → Command
        ProductUseCase.CreateProductCommand command = new ProductUseCase.CreateProductCommand(
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.category()
        );

        // 2. Llamar al Port IN
        Product product = productUseCase.createProduct(command);

        // 3. Transformar dominio → DTO de respuesta
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(product));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        Product product = productUseCase.getProductById(id);
        return ResponseEntity.ok(toResponse(product));
    }

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        List<ProductResponse> products = productQueryUseCase.getAllProducts()
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/available")
    @Operation(summary = "Listar productos disponibles (con stock)")
    public ResponseEntity<List<ProductResponse>> getAvailableProducts() {
        List<ProductResponse> products = productQueryUseCase.getAvailableProducts()
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Listar productos por categoría")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(
            @PathVariable ProductCategory category) {
        List<ProductResponse> products = productQueryUseCase.getProductsByCategory(category)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(products);
    }

    @PatchMapping("/{id}/price")
    @Operation(summary = "Actualizar precio del producto")
    public ResponseEntity<ProductResponse> updatePrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePriceRequest request) {
        Product product = productUseCase.updateProductPrice(id, request.price());
        return ResponseEntity.ok(toResponse(product));
    }

    @PostMapping("/{id}/sell")
    @Operation(summary = "Vender producto (reducir stock)")
    public ResponseEntity<ProductResponse> sellProduct(
            @PathVariable Long id,
            @Valid @RequestBody SellProductRequest request) {
        Product product = productUseCase.sellProduct(id, request.quantity());
        return ResponseEntity.ok(toResponse(product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productUseCase.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ============================================================
    // MAPPER LOCAL: Dominio → DTO (podría ser un mapper dedicado)
    // ============================================================
    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory().getDisplayName())
                .available(product.isAvailable())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
