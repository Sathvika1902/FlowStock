package com.flowstock.notification;

import com.flowstock.notification.event.InventoryUpdatedEvent;
import com.flowstock.notification.event.OrderPlacedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listens to both event streams and simulates sending user notifications
 * (email / SMS / push). Here we just log — swap in a real provider later.
 */
@Component
@Slf4j
public class NotificationListener {

    @KafkaListener(topics = "order-events", groupId = "notification-service")
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("📩 [NOTIFY] Order received: {} — {} x {} is being processed...",
                event.getOrderId(), event.getQuantity(), event.getProductId());
    }

    @KafkaListener(topics = "inventory-events", groupId = "notification-service")
    public void onInventoryUpdated(InventoryUpdatedEvent event) {
        if ("RESERVED".equals(event.getStatus())) {
            log.info("✅ [NOTIFY] Order {} CONFIRMED — {} x {} reserved. {} left in stock.",
                    event.getOrderId(), event.getQuantity(), event.getProductId(), event.getRemainingStock());
        } else {
            log.warn("❌ [NOTIFY] Order {} FAILED — {}",
                    event.getOrderId(), event.getMessage());
        }
    }
}
