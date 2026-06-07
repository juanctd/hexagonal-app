package com.example.hexagonal.application.port.out;

import com.example.hexagonal.domain.model.Product;

/**
 * ============================================================
 * PORT OUT - Notificaciones (otro puerto de salida)
 * ============================================================
 * Ejemplo de un segundo puerto de salida. La aplicación usa
 * esta interfaz para enviar notificaciones sin importar si
 * el canal es email, Kafka, SMS u otro.
 * ============================================================
 */
public interface NotificationPort {

    /**
     * Notifica que se creó un producto nuevo.
     */
    void notifyProductCreated(Product product);

    /**
     * Notifica cuando el stock de un producto es bajo.
     */
    void notifyLowStock(Product product, int threshold);
}
