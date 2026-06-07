package com.example.hexagonal.infrastructure.adapter;

import com.example.hexagonal.domain.model.ProductCategory;
import com.example.hexagonal.infrastructure.adapter.in.web.dto.ProductDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ============================================================
 * TEST DE INTEGRACIÓN - REST Controller
 * ============================================================
 * Prueba el flujo completo: HTTP → Controller → Service → H2
 * ============================================================
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("ProductController - Tests de Integración")
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/products - Debe crear producto y retornar 201")
    void shouldCreateProduct() throws Exception {
        var request = new ProductDto.CreateProductRequest(
                "Nuevo Producto IT",
                "Descripción de integración",
                new BigDecimal("200000"),
                15,
                ProductCategory.ELECTRONICS
        );

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nuevo Producto IT"))
                .andExpect(jsonPath("$.stock").value(15))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Debe retornar 404 si no existe")
    void shouldReturn404WhenProductNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/products/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/v1/products - Debe retornar 400 con campos inválidos")
    void shouldReturn400WithInvalidFields() throws Exception {
        var invalidRequest = new ProductDto.CreateProductRequest(
                "", null, new BigDecimal("-100"), -5, null
        );

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.properties.errors").exists());
    }
}
