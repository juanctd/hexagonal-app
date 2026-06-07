package com.example.hexagonal.infrastructure.adapter.out.persistence;

import com.example.hexagonal.application.port.out.NotificationPort;
import com.example.hexagonal.domain.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ============================================================
 * ADAPTADOR DE SALIDA - Notificaciones (implementación Log)
 * ============================================================
 * Implementa el PORT OUT: NotificationPort.
 * Por ahora solo loguea, pero podría cambiarse a Kafka,
 * Email, SMS, etc. sin tocar la lógica de negocio.
 * ============================================================
 */
@Component
public class LogNotificationAdapter implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationAdapter.class);

    @Override
    public void notifyProductCreated(Product product) {
        // En producción esto podría ser: kafka.send("product-created", product)
        log.info("[NOTIFICACIÓN] Producto creado exitosamente: '{}' (ID: {}) - Precio: ${}",
                product.getName(), product.getId(), product.getPrice());
    }

    @Override
    public void notifyLowStock(Product product, int threshold) {
        // En producción: emailService.sendAlert("stock-bajo@empresa.com", ...)
        log.warn("[ALERTA] Stock bajo para '{}' (ID: {}). Stock actual: {}, Umbral: {}",
                product.getName(), product.getId(), product.getStock(), threshold);
    }
}
